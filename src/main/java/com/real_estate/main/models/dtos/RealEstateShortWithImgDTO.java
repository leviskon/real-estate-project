package com.real_estate.main.models.dtos;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealEstateShortWithImgDTO {
    Long id;
    String type;
    String info;
    String address;
    RealtorAgentDataDTO realtor;
    Float price;
    String image;
    Boolean isDeleted;
    String status;
}
