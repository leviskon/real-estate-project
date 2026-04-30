package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.RealEstateCommunicationDTO;
import com.real_estate.main.models.entities.RealEstateCommunication;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface RealEstateCommunicationMapper extends BaseMapper<RealEstateCommunication, RealEstateCommunicationDTO> {
    RealEstateCommunicationMapper INSTANCE = Mappers.getMapper(RealEstateCommunicationMapper.class);

    @Mapping(target = "communicationId", source = "communication.id")
    @Mapping(target = "communicationName", source = "communication.name")
    @Override
    RealEstateCommunicationDTO toDto(RealEstateCommunication realEstateCommunication);

//    @Mapping(target = "communication.id", source = "communicationId")
//    @Mapping(target = "communication.name", source = "communication")
    @Override
    RealEstateCommunication toEntity(RealEstateCommunicationDTO realEstateCommunicationDTO);
}
