package com.planchella.membership.controller;

import com.planchella.community.service.CommunityService;
import com.planchella.membership.service.MembershipService;
import com.planchella.user.service.UserService;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.user.entity.UserEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.auth.security.UserAuthenticationHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/memberships")
@CrossOrigin(origins = "http://localhost:4200/")
public class MembershipController {

    @Autowired
    MembershipService membershipService;

    @Autowired
    UserAuthenticationHelper authHelper;

    @Autowired
    UserService userService;

    @Autowired
    CommunityService communityService;

    @PostMapping("/join/{community_id}/guest")
    public void joinCommunityAsGuest(@PathVariable Long community_id, @RequestHeader("Authorization") String authHeader){
        Long userId = authHelper.extractUserId(authHeader);
        UserEntity user = userService.getUser(userId);
        CommunityEntity community = communityService.getCommunity(community_id);
        this.membershipService.addMembership(user, community, MembershipType.GUEST);
    }

    @PostMapping("/join/{community_id}/member")
    public void joinCommunityAsMember(@PathVariable Long community_id, @RequestHeader("Authorization") String authHeader){
        Long userId = authHelper.extractUserId(authHeader);
        UserEntity user = userService.getUser(userId);
        CommunityEntity community = communityService.getCommunity(community_id);
        this.membershipService.addMembership(user, community, MembershipType.MEMBER);
    }

    @PostMapping("/leave/{community_id}")
    public void leaveCommunity(@PathVariable Long community_id, @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        MembershipEntity membership = membershipService.getMembership(userId, community_id);
        if (membership == null){
            return;
        }
        this.membershipService.removeMembership(membership);
    }
}
