package com.real_estate.main.models.dtos;

import lombok.*;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLPredictionRequestDTO {
    private String district;
    private String propertyType;  // "Квартира" или "Жилой дом"
    private Double currentPricePerSqm;
    private Map<String, Boolean> factors;  // Дополнительные факторы
}
