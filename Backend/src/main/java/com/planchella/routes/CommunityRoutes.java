package com.planchella.routes;

import com.planchella.DTOs.CommunityDTO;
import com.planchella.DTOs.EventDTO;
import com.planchella.Services.CommunityService;
import com.planchella.Services.UserSpecificEventService;
import com.planchella.entities.CommunityEntity;
import com.planchella.entities.EventEntity;
import com.planchella.mappers.CommunityMapper;
import com.planchella.utils.UserAuthenticationHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/community")
@CrossOrigin(origins = "http://localhost:4200/")
public class CommunityRoutes {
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
