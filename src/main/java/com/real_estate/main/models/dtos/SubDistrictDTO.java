package com.real_estate.main.models.dtos;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubDistrictDTO {
    Long id;
    String name;
    String districtId;
    String districtName;
}
