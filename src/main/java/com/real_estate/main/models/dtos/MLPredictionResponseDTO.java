package com.real_estate.main.models.dtos;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLPredictionResponseDTO {
    private String district;
    private String propertyType;
    private Double currentPricePerSqm;
    private Double predictedPrice5Years;
    private Double predictedPrice10Years;
    private Double growth5YearsPercent;
    private Double growth10YearsPercent;
    private Double annualGrowthRate;
    private Map<String, Double> confidenceInterval5y;
    private Map<String, Double> confidenceInterval10y;
    private String trend;
    private String recommendation;
    private Double factorsImpact;  // Общее влияние факторов в %
    private List<Map<String, Object>> appliedFactors;  // Список примененных факторов
}
