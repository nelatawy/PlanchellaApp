package com.planchella.membership.mapper;

import com.planchella.membership.dto.MembershipDTO;
import com.planchella.membership.entity.MembershipEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MembershipMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "communityId", source = "community.id")
    MembershipDTO toDto(MembershipEntity entity);
}
