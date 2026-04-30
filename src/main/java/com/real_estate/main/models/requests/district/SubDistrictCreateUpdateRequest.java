package com.real_estate.main.models.requests.district;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubDistrictCreateUpdateRequest {
    @NotNull
    @NotBlank
    String name;
    @NotNull
    @Positive(message = "ID района должен быть больше нуля")
    Long districtId;
}