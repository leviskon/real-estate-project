package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.ApartmentComplexDTO;
import com.real_estate.main.models.entities.ApartmentComplex;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ApartmentComplexMapper extends BaseMapper<ApartmentComplex, ApartmentComplexDTO>{
    ApartmentComplexMapper INSTANCE = Mappers.getMapper(ApartmentComplexMapper.class);
}
