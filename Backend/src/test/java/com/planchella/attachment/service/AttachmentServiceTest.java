package com.planchella.attachment.service;

import com.planchella.attachment.dto.AttachmentDTO;
import com.planchella.attachment.entity.AttachmentEntity;
import com.planchella.attachment.enums.MimeType;
import com.planchella.attachment.mapper.AttachmentMapper;
import com.planchella.attachment.repository.AttachmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceTest {

    @Mock
    private AttachmentRepository attachmentRepository;

    private AttachmentService service;

    @BeforeEach
    void setUp() {
        service = new AttachmentService(attachmentRepository, Mappers.getMapper(AttachmentMapper.class));
    }

    @Test
    void trackedIdLifecycleAndAcknowledgement() {
        String id = service.generateAttachmentId(true);
        assertTrue(service.isValidAttachmentId(id));

        when(attachmentRepository.saveAttachment(eq(id), any())).thenReturn(128L);

        AttachmentDTO dto = service.saveAttachment(id, MimeType.TEXT_PLAIN, "note.txt", new ByteArrayInputStream(new byte[]{1}));

        assertNotNull(dto);
        assertEquals(128L, dto.getSize());
        assertFalse(service.isValidAttachmentId(id));
        assertTrue(service.isAcknowledged(id));
        verify(attachmentRepository).saveAttachmentMetadata(any(AttachmentEntity.class));
    }

    @Test
    void saveAttachmentRejectsUntrackedId() {
        assertNull(service.saveAttachment("unknown", MimeType.TEXT_PLAIN, "note.txt", new ByteArrayInputStream(new byte[0])));
        verifyNoInteractions(attachmentRepository);
    }
}
