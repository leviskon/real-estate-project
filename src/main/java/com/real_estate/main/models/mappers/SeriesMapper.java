package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.SeriesDTO;
import com.real_estate.main.models.entities.Series;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SeriesMapper extends BaseMapper<Series, SeriesDTO>{

    SeriesMapper INSTANCE = Mappers.getMapper(SeriesMapper.class);

    @Mapping(target = "id", source = "id")
    @Override
    SeriesDTO toDto(Series series);
}
