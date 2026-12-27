package com.planchella.user.controller;

import com.planchella.event.dto.EventDTO;
import com.planchella.membership.dto.MembershipDTO;
import com.planchella.attachment.service.AttachmentService;
import com.planchella.auth.service.AuthUserService;
import com.planchella.community.service.CommunityService;
import com.planchella.event.service.EventService;
import com.planchella.user.service.GoogleIntegrations;
import com.planchella.auth.service.JWTService;
import com.planchella.membership.service.MembershipService;
import com.planchella.search.service.SearchService;
import com.planchella.auth.service.UserDetailsServices;
import com.planchella.user.service.UserService;
import com.planchella.event.service.UserSpecificEventService;
import com.planchella.event.entity.EventEntity;
import com.planchella.user.entity.UserEntity;
import org.springframework.web.bind.annotation.*;

import com.planchella.user.dto.UserDTO;
import com.planchella.user.mapper.UserMapper;
import com.planchella.auth.repository.AuthUserRepository;
import com.planchella.auth.entity.AuthUserEntity;
import com.planchella.auth.security.UserAuthenticationHelper;

import org.springframework.beans.factory.annotation.Autowired;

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
    JWTService jwtService;

    @Autowired
    AuthUserRepository authUserRepository;

    @Autowired
    UserAuthenticationHelper authHelper;
    @Autowired
    private UserSpecificEventService userSpecificEventService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/me")
    public UserDTO getCurrentUser(@RequestHeader("Authorization") String authHeader) {

        // Get JWT token
        String token = authHeader.substring(7); // Remove "Bearer " prefix

        // Get the userId from the token's 'sub' claim
        String userIdStr = jwtService.extractUsername(token);
        Long userId = Long.parseLong(userIdStr);

        // Load the authentication data of the user using the userId
        AuthUserEntity authUser = authUserRepository.findByUserId(userId);
        if (authUser == null) {
            throw new RuntimeException("User not found for userId: " + userId);
        }

        UserEntity user = this.userService.getUser(authUser.getUserId());
        return userMapper.toDto(user);
    }

    @GetMapping("/{user_id}")
    public UserDTO getUser(@PathVariable Long user_id) {
        UserEntity user = this.userService.getUser(user_id);
        return userMapper.toDto(user);
    }

    @GetMapping("/{user_id}/events")
    public List<EventDTO> getUserEvents(@PathVariable Long user_id, @RequestParam int count, @RequestParam int offset,
            @RequestHeader("Authorization") String authHeader) {
        Long requestingUserId = authHelper.extractUserId(authHeader);
        List<EventEntity> events = userService.getUserEvents(user_id, count, offset);
        return userSpecificEventService.enrichEventsForUser(events, requestingUserId);
    }

    @GetMapping("/{user_id}/starred")
    public List<EventDTO> getStarredEvents(@PathVariable Long user_id, @RequestParam int count,
            @RequestParam int offset,
            @RequestHeader("Authorization") String authHeader) {
        Long requestingUserId = authHelper.extractUserId(authHeader);
        List<EventEntity> events = userService.getStarredEvents(user_id, count, offset);
        return userSpecificEventService.enrichEventsForUser(events, requestingUserId);
    }

    @GetMapping("/{user_id}/memberships")
    public List<MembershipDTO> getUserMemberships(@PathVariable Long user_id, @RequestParam int count,
            @RequestParam int offset) {
        UserEntity user = userService.getUser(user_id);
        return membershipService.getMembershipsByUser(user);
    }

    @PatchMapping
    public void updateUser(@RequestBody UserDTO data,
            @RequestHeader("Authorization") String authHeader) {
        Long requestingUserId = authHelper.extractUserId(authHeader);
        this.userService.updateUser(requestingUserId, data);
    }

    @PutMapping
    public void addUser(@RequestBody UserDTO data) {
        this.userService.addUser(data);
    }

    @DeleteMapping
    public void deleteUser(@RequestHeader("Authorization") String authHeader) {
        Long requestingUserId = authHelper.extractUserId(authHeader);
        this.userService.deleteUser(requestingUserId);
    }

    @PostMapping("/eventmail/{event_id}")
    public void addEventMail(@PathVariable Long event_id, @RequestBody EventDTO data,
                             @RequestHeader("Authorization") String authHeader) throws Exception {
        Long requestingUserId = authHelper.extractUserId(authHeader);
        this.userService.sendEventMailToUser(requestingUserId, event_id);
    }

}
