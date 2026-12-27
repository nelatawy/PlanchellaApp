package com.planchella.user.controller;

import com.planchella.auth.security.UserPrincipal;
import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.service.UserSpecificEventService;
import com.planchella.membership.dto.MembershipDTO;
import com.planchella.membership.service.MembershipService;
import com.planchella.user.dto.UserDTO;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.mapper.UserMapper;
import com.planchella.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "http://localhost:4200/")
public class UserController {

    @Autowired
    UserService userService;

    @Autowired
    MembershipService membershipService;

    @Autowired
    private UserSpecificEventService userSpecificEventService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/me")
    public UserDTO getCurrentUser(@AuthenticationPrincipal UserPrincipal principal) {
        UserEntity user = this.userService.getUser(principal.getUserId());
        return userMapper.toDto(user);
    }

    @GetMapping("/{user_id}")
    public UserDTO getUser(@PathVariable Long user_id) {
        UserEntity user = this.userService.getUser(user_id);
        return userMapper.toDto(user);
    }

    @GetMapping("/{user_id}/events")
    public List<EventDTO> getUserEvents(@PathVariable Long user_id, @RequestParam int count, @RequestParam int offset,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<EventEntity> events = userService.getUserEvents(user_id, count, offset);
        return userSpecificEventService.enrichEventsForUser(events, principal.getUserId());
    }

    @GetMapping("/{user_id}/starred")
    public List<EventDTO> getStarredEvents(@PathVariable Long user_id, @RequestParam int count,
            @RequestParam int offset, @AuthenticationPrincipal UserPrincipal principal) {
        List<EventEntity> events = userService.getStarredEvents(user_id, count, offset);
        return userSpecificEventService.enrichEventsForUser(events, principal.getUserId());
    }

    @GetMapping("/{user_id}/memberships")
    public List<MembershipDTO> getUserMemberships(@PathVariable Long user_id, @RequestParam int count,
            @RequestParam int offset) {
        UserEntity user = userService.getUser(user_id);
        return membershipService.getMembershipsByUser(user);
    }

    @PatchMapping
    public void updateUser(@RequestBody UserDTO data,
            @AuthenticationPrincipal UserPrincipal principal) {
        this.userService.updateUser(principal.getUserId(), data);
    }

    @PutMapping
    public void addUser(@RequestBody UserDTO data) {
        this.userService.addUser(data);
    }

    @DeleteMapping
    public void deleteUser(@AuthenticationPrincipal UserPrincipal principal) {
        this.userService.deleteUser(principal.getUserId());
    }

    @PostMapping("/eventmail/{event_id}")
    public void addEventMail(@PathVariable Long event_id, @RequestBody EventDTO data,
            @AuthenticationPrincipal UserPrincipal principal) throws Exception {
        this.userService.sendEventMailToUser(principal.getUserId(), event_id);
    }
}
