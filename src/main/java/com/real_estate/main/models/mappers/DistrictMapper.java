package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.DistrictDTO;
import com.real_estate.main.models.entities.District;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface DistrictMapper extends BaseMapper<District, DistrictDTO>{
    DistrictMapper INSTANCE = Mappers.getMapper(DistrictMapper.class);
}
