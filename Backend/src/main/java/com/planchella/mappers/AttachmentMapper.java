package com.planchella.mappers;

import com.planchella.DTOs.AttachmentDTO;
import com.planchella.entities.AttachmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {

    AttachmentDTO toDto(AttachmentEntity entity);

    @Mapping(target = "event", ignore = true)
    AttachmentEntity toEntity(AttachmentDTO dto);
}
