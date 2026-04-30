package com.real_estate.main.models.requests.realEstate;

import com.real_estate.main.models.enums.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealEstateCreateRequest {
    @NotNull(message = "Тип недвижимости не должен быть пустым")
    RealEstateType type;
    RealEstateDealType dealType;
    RealEstateState state;
    @Positive(message = "ID серии должен быть больше ноля")
    Long seriesId;
    Integer floorAmount;
    Integer floor;
    Integer roomsAmount;
    Float plotArea;
    Float area;
    CommercialRealEstateType commercialRealEstateType;
    @NotNull
    @Positive(message = "ID района должен быть больше ноля")
    Long subDistrictId;
    @Positive(message = "ID ЖК должен быть больше ноля")
    Long apartmentComplexId;
    @NotNull(message = "Выберите тип документа")
    RealEstateDocumentType documentType;
    Float price;
    Float handPrice;
    RealEstateFurniture furniture;
    PaymentType paymentType;
    RealEstateStatus status;
    OfferType offerType;
    @NotNull(message = "ФИО не должны быть пустыми")
    @NotBlank(message = "ФИО не должны быть пустыми")
    String ownerFullName;
    @NotNull(message = "Номер телефона не должен быть пустым")
    @NotBlank(message = "Номер телефона не должен быть пустым")
    String ownerPhone;
    String ownerAdditionalPhone;
    String address;
    String videoLink;
    @NotNull(message = "Описание не должно быть пустым")
    String description;
    @Positive(message = "ID агента должен больше ноля")
    Long realtorId;
    List<Long> communicationIds;
    String note;
}