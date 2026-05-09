package com.real_estate.main.models.dtos;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLPredictionRequestDTO {
    private String district;
    private String propertyType;  // "Квартира" или "Жилой дом"
    private Double currentPricePerSqm;
}
