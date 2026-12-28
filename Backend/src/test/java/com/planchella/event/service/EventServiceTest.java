package com.planchella.event.service;

import com.planchella.attachment.mapper.AttachmentMapper;
import com.planchella.attachment.service.AttachmentService;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.entity.VoteEntity;
import com.planchella.event.enums.VoteType;
import com.planchella.event.mapper.EventMapper;
import com.planchella.event.repository.EventRepository;
import com.planchella.event.repository.StarRepository;
import com.planchella.event.repository.VoteRepository;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.membership.service.MembershipService;
import com.planchella.shared.exception.ApiException;
import com.planchella.shared.util.Requires;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepo;
    @Mock
    private StarRepository starRepo;
    @Mock
    private VoteRepository voteRepo;
    @Mock
    private UserRepository userRepo;
    @Mock
    private AttachmentService attachmentService;
    @Mock
    private MembershipService membershipService;
    @Mock
    private Requires requires;

    private EventService service;

    @BeforeEach
    void setUp() {
        EventMapper eventMapper = Mappers.getMapper(EventMapper.class);
        ReflectionTestUtils.setField(eventMapper, "attachmentMapper", Mappers.getMapper(AttachmentMapper.class));
        service = new EventService(
                eventRepo, starRepo, voteRepo, userRepo, eventMapper, attachmentService, membershipService, requires);
    }

    @Test
    void addEventSetsCountsAndSaves() {
        UserEntity author = new UserEntity();
        author.setId(1L);
        CommunityEntity community = new CommunityEntity();
        community.setId(2L);
        MembershipEntity membership = new MembershipEntity(3L, author, community, MembershipType.CREATOR);

        EventDTO dto = new EventDTO();
        dto.authorId = 1L;
        dto.communityId = 2L;
        dto.title = "Launch";

        when(requires.requiresUser(1L)).thenReturn(author);
        when(requires.requiresCommunity(2L)).thenReturn(community);
        when(membershipService.canUserPostIn(author, community)).thenReturn(true);
        when(requires.requiresMembership(1L, 2L)).thenReturn(membership);

        service.addEvent(dto);

        verify(eventRepo).save(any(EventEntity.class));
    }

    @Test
    void updateEventRejectsNonAuthorWithForbidden() {
        UserEntity author = new UserEntity();
        author.setId(99L);
        EventEntity event = new EventEntity();
        event.setId(10L);
        event.setAuthor(author);

        when(requires.requiresEvent(10L)).thenReturn(event);

        ApiException ex = assertThrows(ApiException.class, () -> service.updateEvent(10L, 1L, new EventDTO()));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(eventRepo, never()).save(any());
    }

    @Test
    void voteEventRejectsVoteTypeNone() {
        assertThrows(IllegalArgumentException.class, () -> service.voteEvent(1L, 10L, VoteType.NONE));
        verifyNoInteractions(requires, voteRepo, eventRepo);
    }

    @Test
    void voteEventSwitchesVoteAndUpdatesCounts() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        EventEntity event = new EventEntity();
        event.setId(10L);
        event.setUpvoteCount(5L);
        event.setDownvoteCount(1L);
        VoteEntity existing = new VoteEntity(user, event, VoteType.UPVOTE);

        when(requires.requiresEvent(10L)).thenReturn(event);
        when(voteRepo.findByUserIdAndEventId(1L, 10L)).thenReturn(Optional.of(existing));

        service.voteEvent(1L, 10L, VoteType.DOWNVOTE);

        assertEquals(4L, event.getUpvoteCount());
        assertEquals(2L, event.getDownvoteCount());
        assertEquals(VoteType.DOWNVOTE, existing.getVoteType());
        verify(voteRepo).save(existing);
        verify(eventRepo).save(event);
    }
}
