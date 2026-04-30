package com.real_estate.main.models.requests.realEstate;

import com.real_estate.main.models.enums.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.Positive;
import java.util.List;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealEstateUpdateRequest {
    RealEstateState state;
    @Positive(message = "ID серии должен быть больше ноля")
    Long seriesId;
    Integer floorAmount;
    Integer floor;
    Integer roomsAmount;
    Float plotArea;
    Float area;
    CommercialRealEstateType commercialRealEstateType;
    @Positive(message = "ID района должен быть больше ноля")
    Long subDistrictId;
    @Positive(message = "ID ЖК должен быть больше ноля")
    Long apartmentComplexId;
    RealEstateDocumentType documentType;
    Float price;
    Float handPrice;
    RealEstateFurniture furniture;
    PaymentType paymentType;
    RealEstateStatus status;
    OfferType offerType;
    String ownerFullName;
    String ownerPhone;
    String ownerAdditionalPhone;
    String address;
    String videoLink;
    String description;
    List<Long> communicationIds;
    Long realtorId;
    String note;
}
