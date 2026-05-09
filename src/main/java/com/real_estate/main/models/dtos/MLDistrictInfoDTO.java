package com.real_estate.main.models.dtos;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLDistrictInfoDTO {
    private String district;
    private List<String> propertyTypes;
    private Double avgPrice;
    private Double minPrice;
    private Double maxPrice;
    private Integer dataPoints;
}
