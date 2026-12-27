package com.planchella.event.controller;

import com.planchella.auth.security.UserAuthenticationHelper;
import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.enums.VoteType;
import com.planchella.event.service.EventService;
import com.planchella.event.service.UserSpecificEventService;
import com.planchella.shared.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/event")
@CrossOrigin(origins = "http://localhost:4200/")
public class EventController {
    @Autowired
    private EventService eventService;

    @Autowired
    private UserSpecificEventService userSpecificEventService;

    @Autowired
    private UserAuthenticationHelper authHelper;

    @GetMapping("/{event_id}")
    public EventDTO getEvent(@PathVariable Long event_id, @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        EventEntity event = eventService.getEvent(event_id);
        if (event == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Event not found");
        }
        return userSpecificEventService.enrichEventForUser(event, userId);
    }

    @PatchMapping("/{event_id}")
    public Map<String, String> updateEvent(@PathVariable Long event_id, @RequestBody EventDTO data,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        eventService.updateEvent(event_id, userId, data);
        return Map.of("message", "updated event successfully");
    }

    @PutMapping
    public Map<String, String> addEvent(@RequestBody EventDTO data,
            @RequestHeader("Authorization") String authHeader) {
        data.authorId = authHelper.extractUserId(authHeader);
        eventService.addEvent(data);
        return Map.of("message", "added event successfully");
    }

    @DeleteMapping("/{event_id}")
    public Map<String, String> deleteEvent(@PathVariable Long event_id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        eventService.deleteEvent(event_id, userId);
        return Map.of("message", "deleted event successfully");
    }

    @PostMapping("/{event_id}/upvote")
    public Map<String, String> upvoteEvent(@PathVariable Long event_id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        eventService.voteEvent(userId, event_id, VoteType.UPVOTE);
        return Map.of("message", "vote event successfully");
    }

    @PostMapping("/{event_id}/downvote")
    public Map<String, String> downvoteEvent(@PathVariable Long event_id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        eventService.voteEvent(userId, event_id, VoteType.DOWNVOTE);
        return Map.of("message", "vote event successfully");
    }

    @PostMapping("/{event_id}/unvote")
    public Map<String, String> unvoteEvent(@PathVariable Long event_id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        eventService.removeVoteEvent(userId, event_id);
        return Map.of("message", "vote event successfully");
    }

    @PostMapping("/{event_id}/star")
    public Map<String, String> starEvent(@PathVariable Long event_id,
            @RequestHeader("Authorization") String authHeader) {
        Long userId = authHelper.extractUserId(authHeader);
        eventService.toggleStarEvent(event_id, userId);
        return Map.of("message", "star event successfully");
    }
}
