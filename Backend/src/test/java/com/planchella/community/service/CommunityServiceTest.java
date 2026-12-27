package com.planchella.community.service;

import com.planchella.community.dto.CommunityDTO;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.community.mapper.CommunityMapper;
import com.planchella.community.repository.CommunityRepository;
import com.planchella.event.repository.EventRepository;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.membership.service.MembershipService;
import com.planchella.shared.util.Requires;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommunityServiceTest {

    @Mock
    private CommunityRepository communityRepo;
    @Mock
    private EventRepository eventRepo;
    @Mock
    private UserService userService;
    @Mock
    private MembershipService membershipService;
    @Mock
    private Requires requires;

    private CommunityService service;

    @BeforeEach
    void setUp() {
        service = new CommunityService(
                communityRepo,
                eventRepo,
                Mappers.getMapper(CommunityMapper.class),
                userService,
                membershipService,
                requires);
    }

    @Test
    void getCommunityPopulatesMemberCount() {
        CommunityEntity community = new CommunityEntity(10L, "Tech", "Desc", "2026-01-01");
        when(requires.requiresCommunity(10L)).thenReturn(community);
        when(membershipService.getMemberCount(10L)).thenReturn(42L);

        CommunityEntity result = service.getCommunity(10L);

        assertEquals(42L, result.getMemberCount());
    }

    @Test
    void addCommunitySavesAndCreatesCreatorMembership() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        CommunityDTO dto = new CommunityDTO();
        dto.name = "Art";
        dto.description = "Drawing";

        when(requires.requiresUser(1L)).thenReturn(user);

        service.addCommunity(dto, 1L);

        verify(communityRepo).save(any(CommunityEntity.class));
        verify(membershipService).addMembership(eq(user), any(CommunityEntity.class), eq(MembershipType.CREATOR));
    }

    @Test
    void updateCommunityRejectsNonCreator() {
        MembershipEntity member = new MembershipEntity(5L, new UserEntity(), new CommunityEntity(), MembershipType.MEMBER);
        when(membershipService.getMembership(1L, 10L)).thenReturn(member);

        assertThrows(IllegalArgumentException.class, () -> service.updateCommunity(10L, 1L, new CommunityDTO()));
        verifyNoInteractions(communityRepo);
    }

    @Test
    void deleteCommunityAllowsCreator() {
        MembershipEntity creator = new MembershipEntity(5L, new UserEntity(), new CommunityEntity(), MembershipType.CREATOR);
        when(membershipService.getMembership(1L, 10L)).thenReturn(creator);

        service.deleteCommunity(10L, 1L);

        verify(communityRepo).deleteById(10L);
    }
}
