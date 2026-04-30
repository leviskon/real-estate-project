package com.real_estate.main.models.entities;

import com.real_estate.main.models.enums.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.List;

@Entity
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "real_estates")
public class RealEstate extends BaseEntity{
    @Column
    @Enumerated(EnumType.STRING)
    RealEstateType type;

    @Column(name = "deal_type")
    @Enumerated(EnumType.STRING)
    RealEstateDealType dealType;

    @Column
    @Enumerated(EnumType.STRING)
    RealEstateState state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id")
    Series series;

    @Column(name = "floors_amount")
    Integer floorAmount;

    @Column
    Integer floor;

    @Column(name = "rooms_amount")
    Integer roomsAmount;

    @Column(name = "plot_area")
    Float plotArea;

    @Column
    Float area;

    @Column(name = "commercial_real_estate_type")
    @Enumerated(EnumType.STRING)
    CommercialRealEstateType commercialRealEstateType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_district_id")
    SubDistrict subDistrict;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_complex_id")
    ApartmentComplex apartmentComplex;

    @Column(name = "document_type")
    @Enumerated(EnumType.STRING)
    RealEstateDocumentType documentType;

    @Column
    Float price;

    @Column(name = "hand_price")
    Float handPrice;

    @Column
    @Enumerated(EnumType.STRING)
    RealEstateFurniture furniture;

    @Column(name = "payment_type")
    @Enumerated(EnumType.STRING)
    PaymentType paymentType;

    @Column
    @Enumerated(EnumType.STRING)
    RealEstateStatus status;

    @Column(name = "offer_type")
    @Enumerated(EnumType.STRING)
    OfferType offerType;

    @Column(name = "owner_full_name")
    String ownerFullName;

    @Column(name = "owner_phone")
    String ownerPhone;

    @Column(name = "owner_additional_phone")
    String ownerAdditionalPhone;

    @Column
    String address;

    @Column(name = "video_link")
    String videoLink;

    @Column(length = 1500)
    String description;

    @Column(length = 500)
    String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "realtor_id")
    User realtor;

    @OneToMany(mappedBy = "realEstate", cascade = CascadeType.ALL)
    List<RealEstateImage> realEstateImageList;

    @OneToMany(mappedBy = "realEstate", cascade = CascadeType.ALL)
    List<RealEstateChangesHistory> realEstateChangesHistories;

    @OneToMany(mappedBy = "realEstate", cascade = CascadeType.ALL)
    List<RealEstateCommunication> realEstateCommunications;

    @Override
    public String toString() {
        String toString =
                type +
                ", " + dealType +
                (state != null ? ", Сост: " + state : "") +
                ((floor != null && floor > 0) && (floorAmount != null && floorAmount > 0) ? ", " + floor + "/" + floorAmount : "") +
                (roomsAmount != null && roomsAmount > 0 ? ", " + roomsAmount + " ком" : "") +
                (plotArea != null && plotArea > 0 ? ", " + plotArea + " соток": "") +
                (area != null && area > 0 ? ", " + area + "м²": "") +
                (commercialRealEstateType != null && type == RealEstateType.COMMERCIAL ? ", " + commercialRealEstateType : "") +
                (subDistrict != null ? ", Район: " + subDistrict.getDistrict().getName() + ", " + subDistrict.getName() : "") +
                (address != null && !address.isEmpty() ? ", адрес: " + address : "") +
                (series != null ? ", Серия: " + series.getName() : "") +
                (apartmentComplex != null && series != null ? ", ЖК: " + apartmentComplex.getName() : "") +
                (documentType != null ? ", " + documentType : "") +
                (price != null && price >= 0 ? ", " + price : "$") +
                (handPrice != null && handPrice >= 0 ? ", на руки: " + handPrice : "") +
                (furniture != null ? ", " + furniture : "") +
                (paymentType != null ? ", оплата: " + paymentType : "") +
                (status != null ? ", " + status : "") +
                (offerType != null ? ", тип пред.: " + offerType : "") +
                ((ownerFullName != null && !ownerFullName.isEmpty() && (ownerPhone != null && !ownerPhone.isEmpty()) && ownerAdditionalPhone != null && !ownerAdditionalPhone.isEmpty()) ?
                        ",\nХозяин: " + ownerFullName + ", " + ownerPhone + ", доп: " + ownerAdditionalPhone : "") +
                (videoLink != null && !videoLink.isEmpty() ? ",\nВидео: " + videoLink : "") +
                (description != null ? ",\n description='" + description : "") +
                (realtor != null ? ", Агент: \n" + realtor.getFullName() + "\n" + realtor.getPhoneNumber() + "\n" + realtor.getEmail() : "");

        toString += "\nКоммуникации: ";
        if (realEstateCommunications != null && !realEstateCommunications.isEmpty()){
            int size = realEstateCommunications.size();
            for (int i = 0; i < size - 1; i++){
                toString += realEstateCommunications.get(i).getCommunication().getName() + ", ";

            }
            toString += realEstateCommunications.get(size - 1).getCommunication().getName();
        }

        return toString;
    }
}