package com.real_estate.main.services.ml;

import com.real_estate.main.models.dtos.MLDistrictInfoDTO;
import com.real_estate.main.models.dtos.MLPredictionRequestDTO;
import com.real_estate.main.models.dtos.MLPredictionResponseDTO;

import java.util.List;

public interface MLPredictionService {
    /**
     * Прогнозирование цен на недвижимость
     */
    MLPredictionResponseDTO predictPrice(MLPredictionRequestDTO request);
    
    /**
     * Получение списка доступных районов
     */
    List<MLDistrictInfoDTO> getAvailableDistricts();
    
    /**
     * Проверка доступности ML сервиса
     */
    boolean isServiceAvailable();
}
