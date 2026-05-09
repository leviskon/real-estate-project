package com.real_estate.main.controllers;

import com.real_estate.main.models.dtos.MLDistrictInfoDTO;
import com.real_estate.main.models.dtos.MLPredictionRequestDTO;
import com.real_estate.main.models.dtos.MLPredictionResponseDTO;
import com.real_estate.main.services.ml.MLPredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ml")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MLPredictionController {
    
    private final MLPredictionService mlPredictionService;
    
    /**
     * Прогнозирование цен на недвижимость
     */
    @PostMapping("/predict")
    public ResponseEntity<MLPredictionResponseDTO> predictPrice(
            @Valid @RequestBody MLPredictionRequestDTO request) {
        log.info("Получен запрос на прогноз: район={}, тип={}", 
            request.getDistrict(), request.getPropertyType());
        
        MLPredictionResponseDTO response = mlPredictionService.predictPrice(request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Получение списка доступных районов и типов недвижимости
     */
    @GetMapping("/districts")
    public ResponseEntity<List<MLDistrictInfoDTO>> getAvailableDistricts() {
        log.info("Получен запрос на список районов");
        
        List<MLDistrictInfoDTO> districts = mlPredictionService.getAvailableDistricts();
        return ResponseEntity.ok(districts);
    }
    
    /**
     * Проверка доступности ML сервиса
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkHealth() {
        boolean isAvailable = mlPredictionService.isServiceAvailable();
        
        return ResponseEntity.ok(Map.of(
            "ml_service_available", isAvailable,
            "status", isAvailable ? "healthy" : "unavailable"
        ));
    }
}
