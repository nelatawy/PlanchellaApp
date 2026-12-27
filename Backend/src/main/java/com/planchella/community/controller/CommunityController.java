package com.planchella.community.controller;

import com.planchella.community.dto.CommunityDTO;
import com.planchella.event.dto.EventDTO;
import com.planchella.community.service.CommunityService;
import com.planchella.event.service.UserSpecificEventService;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.event.entity.EventEntity;
import com.planchella.community.mapper.CommunityMapper;
import com.planchella.auth.security.UserAuthenticationHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/community")
@CrossOrigin(origins = "http://localhost:4200/")
public class CommunityController {
    @Autowired
    CommunityService communityService;

    @Autowired
    UserAuthenticationHelper authHelper;

    @Autowired
    private UserSpecificEventService userSpecificEventService;

    @Autowired
    private CommunityMapper communityMapper;

    @GetMapping("/{community_id}")
    public CommunityDTO getCommunity(@PathVariable Long community_id) {
        CommunityEntity community = this.communityService.getCommunity(community_id);
        return communityMapper.toDto(community);
    }

    @GetMapping("/{community_id}/events")
    public List<EventDTO> getCommunityEvents(@PathVariable Long community_id, @RequestParam int count,
            @RequestParam int offset, @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        List<EventEntity> events = communityService.getCommunityEvents(community_id, count, offset);
        return userSpecificEventService.enrichEventsForUser(events, userId);
    }

    @PatchMapping("/{community_id}")
    public void updateCommunity(@PathVariable Long community_id, @RequestBody CommunityDTO data,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        this.communityService.updateCommunity(community_id, userId, data);
    }

    @PutMapping
    public void addCommunity(@RequestBody CommunityDTO data, @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        this.communityService.addCommunity(data, userId);
    }

    @DeleteMapping("/{community_id}")
    public void deleteCommunity(@PathVariable Long community_id, @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        System.out.println(userId);
        this.communityService.deleteCommunity(community_id, userId);
    }

    // @GetMapping("/{community_id}/events")
    // public List<EventDTO> getEvents(@PathVariable Long community_id,
    // @RequestParam int count){
    //
    // }
}
