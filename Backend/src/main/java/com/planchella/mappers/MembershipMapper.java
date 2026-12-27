package com.planchella.mappers;

import com.planchella.DTOs.MembershipDTO;
import com.planchella.entities.MembershipEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MembershipMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "communityId", source = "community.id")
    MembershipDTO toDto(MembershipEntity entity);
}
