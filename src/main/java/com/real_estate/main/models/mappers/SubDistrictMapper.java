package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.SubDistrictDTO;
import com.real_estate.main.models.entities.SubDistrict;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SubDistrictMapper extends BaseMapper<SubDistrict, SubDistrictDTO>{
    SubDistrictMapper INSTANCE = Mappers.getMapper(SubDistrictMapper.class);

    @Mapping(target = "districtId", source = "district.id")
    @Mapping(target = "districtName", source = "district.name")
    @Override
    SubDistrictDTO toDto(SubDistrict subDistrict);
}
