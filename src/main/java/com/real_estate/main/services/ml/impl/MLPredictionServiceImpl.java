package com.real_estate.main.services.ml.impl;

import com.real_estate.main.exceptions.impl.ExpectationFailedException;
import com.real_estate.main.models.dtos.MLDistrictInfoDTO;
import com.real_estate.main.models.dtos.MLPredictionRequestDTO;
import com.real_estate.main.models.dtos.MLPredictionResponseDTO;
import com.real_estate.main.services.ml.MLPredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MLPredictionServiceImpl implements MLPredictionService {
    
    private final RestTemplate restTemplate;
    
    @Value("${ml.service.url:http://localhost:5000}")
    private String mlServiceUrl;
    
    @Override
    public MLPredictionResponseDTO predictPrice(MLPredictionRequestDTO request) {
        String url = mlServiceUrl + "/predict";
        
        try {
            log.info("Отправка запроса на прогноз в ML сервис: {}", url);
            log.debug("Параметры запроса: район={}, тип={}, цена={}", 
                request.getDistrict(), request.getPropertyType(), request.getCurrentPricePerSqm());
            
            // Подготовка запроса
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // Создание тела запроса с правильными именами полей для Python API
            Map<String, Object> requestBody = Map.of(
                "district", request.getDistrict(),
                "property_type", request.getPropertyType(),
                "current_price_per_sqm", request.getCurrentPricePerSqm() != null ? 
                    request.getCurrentPricePerSqm() : 0.0
            );
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // Отправка запроса
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                
                // Маппинг ответа
                MLPredictionResponseDTO result = MLPredictionResponseDTO.builder()
                    .district((String) body.get("district"))
                    .propertyType((String) body.get("property_type"))
                    .currentPricePerSqm(getDoubleValue(body.get("current_price_per_sqm")))
                    .predictedPrice5Years(getDoubleValue(body.get("predicted_price_5_years")))
                    .predictedPrice10Years(getDoubleValue(body.get("predicted_price_10_years")))
                    .growth5YearsPercent(getDoubleValue(body.get("growth_5_years_percent")))
                    .growth10YearsPercent(getDoubleValue(body.get("growth_10_years_percent")))
                    .annualGrowthRate(getDoubleValue(body.get("annual_growth_rate")))
                    .confidenceInterval5y((Map<String, Double>) body.get("confidence_interval_5y"))
                    .confidenceInterval10y((Map<String, Double>) body.get("confidence_interval_10y"))
                    .trend((String) body.get("trend"))
                    .recommendation((String) body.get("recommendation"))
                    .build();
                
                log.info("Прогноз успешно получен: рост за 10 лет = {}%", result.getGrowth10YearsPercent());
                return result;
            } else {
                throw new ExpectationFailedException("ML сервис вернул некорректный ответ");
            }
            
        } catch (RestClientException e) {
            log.error("Ошибка при обращении к ML сервису: {}", e.getMessage());
            throw new ExpectationFailedException(
                "Не удалось получить прогноз. ML сервис недоступен. Убедитесь, что сервис запущен на " + mlServiceUrl
            );
        } catch (Exception e) {
            log.error("Неожиданная ошибка при прогнозировании: {}", e.getMessage(), e);
            throw new ExpectationFailedException("Ошибка при получении прогноза: " + e.getMessage());
        }
    }
    
    @Override
    public List<MLDistrictInfoDTO> getAvailableDistricts() {
        String url = mlServiceUrl + "/districts";
        
        try {
            log.info("Получение списка районов из ML сервиса: {}", url);
            
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<Map<String, Object>> body = response.getBody();
                
                return body.stream()
                    .map(item -> MLDistrictInfoDTO.builder()
                        .district((String) item.get("district"))
                        .propertyTypes((List<String>) item.get("property_types"))
                        .avgPrice(getDoubleValue(item.get("avg_price")))
                        .minPrice(getDoubleValue(item.get("min_price")))
                        .maxPrice(getDoubleValue(item.get("max_price")))
                        .dataPoints(getIntegerValue(item.get("data_points")))
                        .build())
                    .toList();
            }
            
            return Collections.emptyList();
            
        } catch (RestClientException e) {
            log.error("Ошибка при получении списка районов: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
    
    @Override
    public boolean isServiceAvailable() {
        String url = mlServiceUrl + "/health";
        
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.warn("ML сервис недоступен: {}", e.getMessage());
            return false;
        }
    }
    
    // Вспомогательные методы
    private Double getDoubleValue(Object value) {
        if (value == null) return 0.0;
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }
    
    private Integer getIntegerValue(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }
}
