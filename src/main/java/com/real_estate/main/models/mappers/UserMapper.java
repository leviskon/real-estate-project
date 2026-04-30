package com.real_estate.main.models.mappers;

import com.real_estate.main.models.dtos.UserDTO;
import com.real_estate.main.models.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserMapper extends BaseMapper<User, UserDTO> {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Mapping(target = "createDateTime", source = "createDateTime")
    @Override
    UserDTO toDto(User user);
}
