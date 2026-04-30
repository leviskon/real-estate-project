package com.real_estate.main.models.dtos;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DistrictDTO {
    Long id;
    String name;
    List<SubDistrictDTO> subDistrictDTOS;
}
