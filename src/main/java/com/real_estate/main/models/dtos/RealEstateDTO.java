package com.real_estate.main.models.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealEstateDTO {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Long id;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String type;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String dealType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String state;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Long seriesId;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String series;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Integer floorAmount;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Integer floor;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Integer roomsAmount;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Float plotArea;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Float area;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String commercialRealEstateType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String districtName;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Long subDistrictId;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String subDistrictName;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Long apartmentComplexId;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String apartmentComplexName;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String documentType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Float price;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Float handPrice;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String furniture;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String paymentType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String status;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String ownerFullName;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String ownerPhone;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String ownerAdditionalPhone;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String address;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String videoLink;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String description;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String offerType;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<String> communications;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<RealEstateCommunicationDTO> realEstateCommunicationDTOS;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<String> images;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<RealEstateImageDTO> realEstateImageDTOS;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    List<RealEstateChangesHistoryDTO> histories;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    RealEstateShortDTO shortInfo;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String imageErrors;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String note;
}
