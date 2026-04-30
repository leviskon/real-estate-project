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
@Table(name = "districts")
public class District extends BaseEntity{
    String name;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "district")
    List<SubDistrict> subDistricts;
}
