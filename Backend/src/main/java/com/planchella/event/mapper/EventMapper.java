package com.planchella.event.mapper;

import com.planchella.attachment.mapper.AttachmentMapper;

import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = AttachmentMapper.class)
public interface EventMapper {

    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "communityId", source = "community.id")
    @Mapping(target = "expirationDate", source = "expirationTime")
    @Mapping(target = "isStarred", ignore = true)
    @Mapping(target = "isUpvoted", ignore = true)
    @Mapping(target = "isDownVoted", ignore = true)
    EventDTO toDto(EventEntity entity);

    @Mapping(target = "author", ignore = true)
    @Mapping(target = "community", ignore = true)
    @Mapping(target = "expirationTime", source = "expirationDate")
    @Mapping(target = "attachments", ignore = true)
    EventEntity toEntity(EventDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "community", ignore = true)
    @Mapping(target = "creationDate", ignore = true)
    @Mapping(target = "expirationTime", ignore = true)
    @Mapping(target = "upvoteCount", ignore = true)
    @Mapping(target = "downvoteCount", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    void updateEntity(EventDTO dto, @MappingTarget EventEntity entity);
}
