package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.CommunicationDTO;
import com.real_estate.main.models.entities.Communication;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CommunicationMapper extends BaseMapper<Communication, CommunicationDTO>{
    CommunicationMapper INSTANCE = Mappers.getMapper(CommunicationMapper.class);
}
