package com.real_estate.main.models.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealEstateAdvertisementDTO {
    Long id;
    RealEstateShortWithImgDTO realEstateShortWithImgDTO;
    Long advertisementId;
    String advertisementName;
    String advertisementSocialMedia;
    String realtorFullNameByCreated;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    LocalDateTime createdDate;
}