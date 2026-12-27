package com.planchella.search.controller;

import com.planchella.community.dto.CommunityDTO;
import com.planchella.event.dto.EventDTO;
import com.planchella.user.dto.UserDTO;
import com.planchella.search.service.SearchService;
import com.planchella.community.mapper.CommunityMapper;
import com.planchella.event.mapper.EventMapper;
import com.planchella.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@CrossOrigin(origins = "http://localhost:4200/")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @Autowired
    private EventMapper eventMapper;

    @Autowired
    private CommunityMapper communityMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/events")
    public List<EventDTO> searchEvents(@RequestParam String keywords, @RequestParam int count,
            @RequestParam int offset) {
        return searchService.searchEvents(keywords, count, offset)
                .stream().map(eventMapper::toDto).toList();
    }

    @GetMapping("/communities")
    public List<CommunityDTO> searchCommunities(@RequestParam String keywords, @RequestParam int count,
            @RequestParam int offset) {
        return searchService.searchCommunity(keywords, count, offset)
                .stream().map(communityMapper::toDto).toList();
    }

    @GetMapping("/communities/{community_id}/events")
    public List<EventDTO> searchInCommunities(@RequestParam String keywords, @PathVariable Long community_id,
                                                  @RequestParam int count, @RequestParam int offset){
        return searchService.searchEventsInCommunity(keywords, community_id, count, offset)
                .stream().map(eventMapper::toDto).toList();
    }


    @GetMapping("/users")
    public List<UserDTO> searchUsers(@RequestParam String keywords, @RequestParam int count, @RequestParam int offset) {
        return searchService.searchUser(keywords, count, offset)
                .stream().map(userMapper::toDto).toList();
    }
}
