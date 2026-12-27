package com.planchella.community.controller;

import com.planchella.auth.security.UserPrincipal;
import com.planchella.community.dto.CommunityDTO;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.community.mapper.CommunityMapper;
import com.planchella.community.service.CommunityService;
import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.service.UserSpecificEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/community")
@CrossOrigin(origins = "http://localhost:4200/")
public class CommunityController {
    @Autowired
    CommunityService communityService;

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
            @RequestParam int offset, @AuthenticationPrincipal UserPrincipal principal) {
        List<EventEntity> events = communityService.getCommunityEvents(community_id, count, offset);
        return userSpecificEventService.enrichEventsForUser(events, principal.getUserId());
    }

    @PatchMapping("/{community_id}")
    public void updateCommunity(@PathVariable Long community_id, @RequestBody CommunityDTO data,
            @AuthenticationPrincipal UserPrincipal principal) {
        this.communityService.updateCommunity(community_id, principal.getUserId(), data);
    }

    @PutMapping
    public void addCommunity(@RequestBody CommunityDTO data, @AuthenticationPrincipal UserPrincipal principal) {
        this.communityService.addCommunity(data, principal.getUserId());
    }

    @DeleteMapping("/{community_id}")
    public void deleteCommunity(@PathVariable Long community_id, @AuthenticationPrincipal UserPrincipal principal) {
        this.communityService.deleteCommunity(community_id, principal.getUserId());
    }
}
