package com.planchella.shared.util;

import com.planchella.community.entity.CommunityEntity;
import com.planchella.community.repository.CommunityRepository;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.repository.EventRepository;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.membership.repository.MembershipRepository;
import com.planchella.shared.exception.ApiException;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class Requires {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    public UserEntity requiresUser(Long userId) {
        if (userId == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public void requiresUserExists(Long userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    public EventEntity requiresEvent(Long eventId) {
        if (eventId == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    public CommunityEntity requiresCommunity(Long communityId) {
        if (communityId == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Community not found");
        }
        return communityRepository.findById(communityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Community not found"));
    }

    public MembershipEntity requiresMembership(Long userId, Long communityId) {
        if (userId == null || communityId == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Membership not found");
        }
        return membershipRepository.findFirstByUserIdAndCommunityId(userId, communityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Membership not found"));
    }
}
