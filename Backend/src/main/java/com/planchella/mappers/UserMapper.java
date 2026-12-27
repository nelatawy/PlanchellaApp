package com.planchella.mappers;

import com.planchella.DTOs.UserDTO;
import com.planchella.entities.UserEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDto(UserEntity entity);

    @Mapping(target = "memberships", ignore = true)
    UserEntity toEntity(UserDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "memberships", ignore = true)
    void updateEntity(UserDTO dto, @MappingTarget UserEntity entity);
}
