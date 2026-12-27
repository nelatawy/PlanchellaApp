package com.planchella.membership.service;

import com.planchella.membership.dto.MembershipDTO;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.user.entity.UserEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.membership.mapper.MembershipMapper;
import com.planchella.membership.repository.MembershipRepository;
import com.planchella.shared.util.IdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class MembershipService {

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private MembershipMapper membershipMapper;

    // Service-layer caching - survives across object instances
    private final ConcurrentHashMap<Long, List<MembershipDTO>> userMembershipsCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, List<MembershipDTO>> communityMembershipsCache = new ConcurrentHashMap<>();

    public MembershipEntity getMembership(Long membershipId) {
        return membershipRepository.findById(membershipId).orElse(null);
    }

    public MembershipEntity getMembership(Long userId, Long communityId) {
        return membershipRepository.findFirstByUserIdAndCommunityId(userId, communityId).orElse(null);
    }

    /**
     * Get all memberships for a user with caching.
     */
    public List<MembershipDTO> getMembershipsByUser(UserEntity user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        return userMembershipsCache.computeIfAbsent(user.getId(),
                userId -> membershipRepository.findByUserId(userId).stream()
                        .map(membershipMapper::toDto)
                        .collect(Collectors.toList()));
    }

    /**
     * Get all memberships for a community with caching.
     */
    public List<MembershipDTO> getMembershipsByCommunity(CommunityEntity community) {
        if (community == null) {
            throw new IllegalArgumentException("Community cannot be null");
        }
        return communityMembershipsCache.computeIfAbsent(community.getId(),
                communityId -> membershipRepository.findByCommunityId(communityId).stream()
                        .map(membershipMapper::toDto)
                        .collect(Collectors.toList()));
    }

    /**
     * Get the number of members in a community.
     */
    public Long getMemberCount(Long communityId) {
        if (communityId == null) {
            return 0L;
        }
        return (long) membershipRepository.findByCommunityId(communityId).size();
    }

    /**
     * Business logic: Check if user can post in a community.
     */
    public boolean canUserPostIn(UserEntity user, CommunityEntity community) {
        if (user == null || community == null) {
            return false;
        }
        return getMembershipsByUser(user).stream()
                .anyMatch(m -> m.getCommunityId().equals(community.getId()) && m.getType().canPost());
    }

    /**
     * Business logic: Get all member IDs with a specific role in a community.
     */
    public List<Long> getMemberIDsByRole(CommunityEntity community, MembershipType type) {
        return getMembershipsByCommunity(community).stream()
                .filter(m -> m.getType() == type)
                .map(MembershipDTO::getUserId)
                .collect(Collectors.toList());
    }

    /**
     * Add a membership with cache invalidation.
     * Transactional to ensure membership is saved and cache invalidated atomically.
     */
    @Transactional
    public void addMembership(UserEntity user, CommunityEntity community, MembershipType type) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (community == null) {
            throw new IllegalArgumentException("Community cannot be null");
        }

        MembershipEntity membership = new MembershipEntity(IdGenerator.generateId(), user, community, type);
        membershipRepository.save(membership);
        invalidateUserCache(user.getId());
        invalidateCommunityCache(community.getId());
    }

    @Transactional
    public void removeMembership(MembershipEntity membership) {
        Long userId = membership.getUser().getId();
        Long communityId = membership.getCommunity().getId();
        membershipRepository.deleteById(membership.getId());
        invalidateUserCache(userId);
        invalidateCommunityCache(communityId);
    }

    // Cache management
    public void invalidateUserCache(Long userId) {
        userMembershipsCache.remove(userId);
    }

    public void invalidateCommunityCache(Long communityId) {
        communityMembershipsCache.remove(communityId);
    }

    public void clearAllCaches() {
        userMembershipsCache.clear();
        communityMembershipsCache.clear();
    }
}
