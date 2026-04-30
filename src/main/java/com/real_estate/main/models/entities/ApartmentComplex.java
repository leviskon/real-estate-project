package com.real_estate.main.models.entities;

import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.List;

@Entity
@Builder
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "apartment_complexes")
public class ApartmentComplex extends BaseEntity{
    String name;

    @OneToMany(mappedBy = "apartmentComplex", cascade = CascadeType.ALL)
    List<RealEstate> realEstates;
}
