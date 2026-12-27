package com.planchella.community.service;

import com.planchella.membership.service.MembershipService;
import com.planchella.user.service.UserService;

import com.planchella.community.dto.CommunityDTO;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.event.entity.EventEntity;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.user.entity.UserEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.community.mapper.CommunityMapper;
import com.planchella.community.repository.CommunityRepository;
import com.planchella.event.repository.EventRepository;
import com.planchella.shared.util.IdGenerator;
import com.planchella.shared.util.PaginationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CommunityService {

    @Autowired
    private CommunityRepository communityRepo;

    @Autowired
    private EventRepository eventRepo;

    @Autowired
    private CommunityMapper communityMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private MembershipService membershipService;

    public CommunityEntity getCommunity(Long communityId) {
        CommunityEntity community = communityRepo.findById(communityId).orElse(null);
        if (community != null) {
            community.setMemberCount(membershipService.getMemberCount(communityId));
        }
        return community;
    }

    @Transactional
    public void updateCommunity(Long communityId, Long userId, CommunityDTO newCommunityData) {
        MembershipEntity membership = membershipService.getMembership(userId, communityId);
        if (membership == null || membership.getType() != MembershipType.CREATOR) {
            throw new IllegalArgumentException("Users can't edit communities that they haven't created");
        }
        CommunityEntity community = communityRepo.findById(communityId).orElse(null);
        if (community != null) {
            communityMapper.updateEntity(newCommunityData, community);
            communityRepo.save(community);
        }
    }

    @Transactional
    public void addCommunity(CommunityDTO communityDto, Long userId) {
        // Validate user exists before creating community
        UserEntity user = userService.getUser(userId);
        if (user == null) {
            throw new IllegalArgumentException("User with ID " + userId + " does not exist. Cannot create community.");
        }

        CommunityEntity community = communityMapper.toEntity(communityDto);
        community.setId(IdGenerator.generateId());
        community.setCreatedAt(new java.util.Date().toString());

        communityRepo.save(community);

        // Create creator membership for the user who created the community
        membershipService.addMembership(user, community, MembershipType.CREATOR);
    }

    @Transactional
    public void deleteCommunity(Long communityId, Long userId) {
        MembershipEntity membership = membershipService.getMembership(userId, communityId);
        if (membership == null || membership.getType() != MembershipType.CREATOR) {
            throw new IllegalArgumentException("Users can only delete communities that they have created");
        }
        communityRepo.deleteById(communityId);
    }

    public List<EventEntity> getCommunityEvents(Long communityId, int count, int offset) {
        return eventRepo.findByCommunityIdAndExpirationTimeGreaterThanEqual(
                communityId, Instant.now().toString(), PaginationUtils.toPageable(count, offset));
    }

}
