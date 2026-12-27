package com.planchella.community.mapper;

import com.planchella.community.dto.CommunityDTO;
import com.planchella.community.entity.CommunityEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CommunityMapper {

    CommunityDTO toDto(CommunityEntity entity);

    @Mapping(target = "memberships", ignore = true)
    CommunityEntity toEntity(CommunityDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "memberCount", ignore = true)
    @Mapping(target = "memberships", ignore = true)
    void updateEntity(CommunityDTO dto, @MappingTarget CommunityEntity entity);
}
