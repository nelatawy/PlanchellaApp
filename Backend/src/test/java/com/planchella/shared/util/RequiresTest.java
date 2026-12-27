package com.planchella.shared.util;

import com.planchella.community.repository.CommunityRepository;
import com.planchella.event.repository.EventRepository;
import com.planchella.membership.repository.MembershipRepository;
import com.planchella.shared.exception.ApiException;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequiresTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EventRepository eventRepository;
    @Mock
    private CommunityRepository communityRepository;
    @Mock
    private MembershipRepository membershipRepository;

    @InjectMocks
    private Requires requires;

    @Test
    void requiresUserReturnsEntityOrThrows404() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertSame(user, requires.requiresUser(1L));
        ApiException ex = assertThrows(ApiException.class, () -> requires.requiresUser(2L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void requiresMissingEventCommunityMembershipThrows404() {
        when(eventRepository.findById(9L)).thenReturn(Optional.empty());
        when(communityRepository.findById(9L)).thenReturn(Optional.empty());
        when(membershipRepository.findFirstByUserIdAndCommunityId(1L, 9L)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ApiException.class, () -> requires.requiresEvent(9L)).getStatus());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ApiException.class, () -> requires.requiresCommunity(9L)).getStatus());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ApiException.class, () -> requires.requiresMembership(1L, 9L)).getStatus());
    }
}
