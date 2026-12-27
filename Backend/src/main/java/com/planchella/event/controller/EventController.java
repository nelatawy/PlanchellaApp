package com.planchella.event.controller;

import com.planchella.auth.security.UserPrincipal;
import com.planchella.event.dto.EventDTO;
import com.planchella.event.enums.VoteType;
import com.planchella.event.service.EventService;
import com.planchella.event.service.UserSpecificEventService;
import com.planchella.shared.dto.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/event")
@CrossOrigin(origins = "http://localhost:4200/")
public class EventController {
    @Autowired
    private EventService eventService;

    @Autowired
    private UserSpecificEventService userSpecificEventService;

    @GetMapping("/{event_id}")
    public EventDTO getEvent(@PathVariable Long event_id, @AuthenticationPrincipal UserPrincipal principal) {
        return userSpecificEventService.enrichEventForUser(eventService.getEvent(event_id), principal.getUserId());
    }

    @PatchMapping("/{event_id}")
    public MessageResponse updateEvent(@PathVariable Long event_id, @RequestBody EventDTO data,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.updateEvent(event_id, principal.getUserId(), data);
        return new MessageResponse("updated event successfully");
    }

    @PutMapping
    public MessageResponse addEvent(@RequestBody EventDTO data,
            @AuthenticationPrincipal UserPrincipal principal) {
        data.authorId = principal.getUserId();
        eventService.addEvent(data);
        return new MessageResponse("added event successfully");
    }

    @DeleteMapping("/{event_id}")
    public MessageResponse deleteEvent(@PathVariable Long event_id,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.deleteEvent(event_id, principal.getUserId());
        return new MessageResponse("deleted event successfully");
    }

    @PostMapping("/{event_id}/upvote")
    public MessageResponse upvoteEvent(@PathVariable Long event_id,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.voteEvent(principal.getUserId(), event_id, VoteType.UPVOTE);
        return new MessageResponse("vote event successfully");
    }

    @PostMapping("/{event_id}/downvote")
    public MessageResponse downvoteEvent(@PathVariable Long event_id,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.voteEvent(principal.getUserId(), event_id, VoteType.DOWNVOTE);
        return new MessageResponse("vote event successfully");
    }

    @PostMapping("/{event_id}/unvote")
    public MessageResponse unvoteEvent(@PathVariable Long event_id,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.removeVoteEvent(principal.getUserId(), event_id);
        return new MessageResponse("vote event successfully");
    }

    @PostMapping("/{event_id}/star")
    public MessageResponse starEvent(@PathVariable Long event_id,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.toggleStarEvent(event_id, principal.getUserId());
        return new MessageResponse("star event successfully");
    }
}
