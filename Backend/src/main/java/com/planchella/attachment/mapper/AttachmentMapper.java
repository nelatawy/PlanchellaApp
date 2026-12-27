package com.planchella.attachment.mapper;

import com.planchella.attachment.dto.AttachmentDTO;
import com.planchella.attachment.entity.AttachmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {

    AttachmentDTO toDto(AttachmentEntity entity);

    @Mapping(target = "event", ignore = true)
    AttachmentEntity toEntity(AttachmentDTO dto);
}
