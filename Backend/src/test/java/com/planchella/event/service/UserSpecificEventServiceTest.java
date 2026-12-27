package com.planchella.event.service;

import com.planchella.attachment.mapper.AttachmentMapper;
import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.entity.StarEntity;
import com.planchella.event.entity.VoteEntity;
import com.planchella.event.enums.VoteType;
import com.planchella.event.mapper.EventMapper;
import com.planchella.event.repository.StarRepository;
import com.planchella.event.repository.VoteRepository;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserSpecificEventServiceTest {

    @Mock
    private StarRepository starRepo;
    @Mock
    private VoteRepository voteRepo;
    @Mock
    private UserRepository userRepo;

    private UserSpecificEventService service;

    @BeforeEach
    void setUp() {
        EventMapper eventMapper = Mappers.getMapper(EventMapper.class);
        ReflectionTestUtils.setField(eventMapper, "attachmentMapper", Mappers.getMapper(AttachmentMapper.class));

        service = new UserSpecificEventService();
        ReflectionTestUtils.setField(service, "starRepo", starRepo);
        ReflectionTestUtils.setField(service, "voteRepo", voteRepo);
        ReflectionTestUtils.setField(service, "userRepo", userRepo);
        ReflectionTestUtils.setField(service, "eventMapper", eventMapper);
    }

    @Test
    void enrichEventsForUserBatchesStarAndVoteLookups() {
        UserEntity user = new UserEntity();
        user.setId(99L);

        EventEntity e1 = new EventEntity();
        e1.setId(1L);
        EventEntity e2 = new EventEntity();
        e2.setId(2L);

        when(userRepo.existsById(99L)).thenReturn(true);
        when(starRepo.findByUserIdAndEventIdIn(99L, List.of(1L, 2L)))
                .thenReturn(List.of(new StarEntity(user, e1)));
        when(voteRepo.findByUserIdAndEventIdIn(99L, List.of(1L, 2L)))
                .thenReturn(List.of(new VoteEntity(user, e2, VoteType.DOWNVOTE)));

        List<EventDTO> result = service.enrichEventsForUser(List.of(e1, e2), 99L);

        assertEquals(2, result.size());
        assertTrue(result.get(0).isStarred);
        assertEquals(VoteType.NONE, result.get(0).voteType);
        assertFalse(result.get(1).isStarred);
        assertEquals(VoteType.DOWNVOTE, result.get(1).voteType);

        verify(userRepo, times(1)).existsById(99L);
        verify(starRepo, times(1)).findByUserIdAndEventIdIn(99L, List.of(1L, 2L));
        verify(voteRepo, times(1)).findByUserIdAndEventIdIn(99L, List.of(1L, 2L));
        verifyNoMoreInteractions(userRepo, starRepo, voteRepo);
    }
}
