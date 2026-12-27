package com.planchella.membership.service;

import com.planchella.community.entity.CommunityEntity;
import com.planchella.membership.dto.MembershipDTO;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.membership.mapper.MembershipMapper;
import com.planchella.membership.repository.MembershipRepository;
import com.planchella.user.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembershipServiceTest {

    @Mock
    private MembershipRepository membershipRepository;

    private MembershipService service;

    @BeforeEach
    void setUp() {
        service = new MembershipService(membershipRepository, Mappers.getMapper(MembershipMapper.class));
    }

    @Test
    void canUserPostInCachesUserMemberships() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        CommunityEntity community = new CommunityEntity();
        community.setId(10L);

        when(membershipRepository.findByUserId(1L))
                .thenReturn(List.of(new MembershipEntity(5L, user, community, MembershipType.MEMBER)));

        assertTrue(service.canUserPostIn(user, community));
        assertTrue(service.canUserPostIn(user, community));
        verify(membershipRepository, times(1)).findByUserId(1L);
    }

    @Test
    void addMembershipInvalidatesCache() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        CommunityEntity community = new CommunityEntity();
        community.setId(10L);

        when(membershipRepository.findByUserId(1L)).thenReturn(List.of());
        assertFalse(service.canUserPostIn(user, community));

        service.addMembership(user, community, MembershipType.MEMBER);

        when(membershipRepository.findByUserId(1L))
                .thenReturn(List.of(new MembershipEntity(6L, user, community, MembershipType.MEMBER)));
        assertTrue(service.canUserPostIn(user, community));
        verify(membershipRepository).save(any(MembershipEntity.class));
    }

    @Test
    void getMemberIdsByRoleFiltersByType() {
        UserEntity u1 = new UserEntity();
        u1.setId(1L);
        UserEntity u2 = new UserEntity();
        u2.setId(2L);
        CommunityEntity community = new CommunityEntity();
        community.setId(10L);

        when(membershipRepository.findByCommunityId(10L)).thenReturn(List.of(
                new MembershipEntity(1L, u1, community, MembershipType.CREATOR),
                new MembershipEntity(2L, u2, community, MembershipType.GUEST)));

        List<Long> creators = service.getMemberIDsByRole(community, MembershipType.CREATOR);
        assertEquals(List.of(1L), creators);
    }
}
