package com.planchella.Services;

import com.planchella.domain.Community;
import com.planchella.domain.Event;
import com.planchella.domain.Membership;
import com.planchella.domain.User;
import com.planchella.enums.MembershipType;
import com.planchella.mappers.CommunityMapper;
import com.planchella.mappers.EventMapper;
import com.planchella.repositories.communities.CommunityRepository;
import com.planchella.repositories.events.EventRepository;
import com.planchella.utils.IdGenerator;
import com.planchella.utils.PaginationUtils;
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
    private UserService userService;

    @Autowired
    private MembershipService membershipService;

    public Community getCommunity(Long communityId) {
        Community community = communityRepo.findById(communityId)
                .map(CommunityMapper::entityToDomain)
                .orElse(null);
        if (community != null) {
            community.setMemberCount(membershipService.getMemberCount(communityId));
        }
        return community;
    }

    @Transactional
    public void updateCommunity(Long communityId, Long userId, Community newCommunityData) {
        Membership membership = membershipService.getMembership(userId, communityId);
        if (membership == null || membership.getType() != MembershipType.CREATOR) {
            throw new IllegalArgumentException("Users can't edit communities that they haven't created");
        }
        Community community = communityRepo.findById(communityId)
                .map(CommunityMapper::entityToDomain)
                .orElse(null);
        if (community != null) {
            community.updateByDelta(newCommunityData);
            communityRepo.save(CommunityMapper.domainToEntity(community));
        }
    }

    @Transactional
    public void addCommunity(Community community, Long userId) {
        // Validate user exists before creating community
        User user = userService.getUser(userId);
        if (user == null) {
            throw new IllegalArgumentException("User with ID " + userId + " does not exist. Cannot create community.");
        }

        // Generate and set ID for the community
        community.setId(IdGenerator.generateId());
        community.setCreatedAt(new java.util.Date().toString());

        communityRepo.save(CommunityMapper.domainToEntity(community));

        // Create creator membership for the user who created the community
        // Use existing community object - don't re-fetch within same transaction!
        membershipService.addMembership(user, community, MembershipType.CREATOR);
    }

    @Transactional
    public void deleteCommunity(Long communityId, Long userId) {
        Membership membership = membershipService.getMembership(userId, communityId);
        if (membership == null || membership.getType() != MembershipType.CREATOR) {
            throw new IllegalArgumentException("Users can only delete communities that they have created");
        }
        communityRepo.deleteById(communityId);
    }

    public List<Event> getCommunityEvents(Long communityId, int count, int offset) {
        return eventRepo.findByCommunityIdAndExpirationTimeGreaterThanEqual(
                        communityId, Instant.now().toString(), PaginationUtils.toPageable(count, offset))
                .stream()
                .map(EventMapper::entityToDomain)
                .toList();
    }

}
