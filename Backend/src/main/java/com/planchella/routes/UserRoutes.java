package com.planchella.routes;

import com.planchella.DTOs.EventDTO;
import com.planchella.DTOs.MembershipDTO;
import com.planchella.Services.*;
import com.planchella.entities.EventEntity;
import com.planchella.entities.UserEntity;
import org.springframework.web.bind.annotation.*;

import com.planchella.DTOs.UserDTO;
import com.planchella.mappers.UserMapper;
import com.planchella.repositories.users.AuthUserRepository;
import com.planchella.entities.AuthUserEntity;
import com.planchella.utils.UserAuthenticationHelper;

import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200/")
public class UserRoutes {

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
                             @RequestHeader("Authorization") String authHeader) {
        Long requestingUserId = authHelper.extractUserId(authHeader);
        try {
            this.userService.sendEventMailToUser(requestingUserId, event_id);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

    }

}
