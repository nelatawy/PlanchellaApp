package com.planchella.mappers;

import com.planchella.DTOs.EventDTO;
import com.planchella.entities.AttachmentEntity;
import com.planchella.entities.CommunityEntity;
import com.planchella.entities.EventEntity;
import com.planchella.entities.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EventMapperTest {

    private final EventMapper eventMapper = Mappers.getMapper(EventMapper.class);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(eventMapper, "attachmentMapper", Mappers.getMapper(AttachmentMapper.class));
    }

    @Test
    public void testEntityToDtoMapsIdsAndAttachments() {
        UserEntity author = new UserEntity();
        author.setId(1L);
        CommunityEntity community = new CommunityEntity();
        community.setId(2L);

        EventEntity entity = new EventEntity();
        entity.setId(10L);
        entity.setAuthor(author);
        entity.setCommunity(community);
        entity.setTitle("Test Event");
        entity.setExpirationTime("2026-12-31T00:00:00Z");
        entity.setAttachments(List.of(
                new AttachmentEntity("att1", "file1.png", null, 100),
                new AttachmentEntity("att2", "file2.png", null, 200)));

        EventDTO dto = eventMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(10L, dto.id);
        assertEquals(1L, dto.authorId);
        assertEquals(2L, dto.communityId);
        assertEquals("2026-12-31T00:00:00Z", dto.expirationDate);
        assertEquals(2, dto.attachments.size());
        assertEquals("att1", dto.attachments.get(0).getId());
    }
}
