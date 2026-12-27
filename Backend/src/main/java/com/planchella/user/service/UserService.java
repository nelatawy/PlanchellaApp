package com.planchella.user.service;

import com.planchella.shared.util.DateUtils;

import com.planchella.user.dto.UserDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.entity.StarEntity;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.mapper.UserMapper;
import com.planchella.event.repository.EventRepository;
import com.planchella.event.repository.StarRepository;
import com.planchella.user.repository.UserRepository;
import com.planchella.shared.util.IdGenerator;
import com.planchella.shared.util.PaginationUtils;
import com.planchella.shared.util.Requires;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private StarRepository starRepo;

    @Autowired
    private EventRepository eventRepo;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GoogleIntegrations googleIntegrations;

    @Autowired
    private Requires requires;

    @Value("${geoapify.api-key}")
    private String geoapifyKey;

    public UserEntity getUser(Long userId) {
        return requires.requiresUser(userId);
    }

    public List<UserEntity> getUsers(Long communityId, int count, int offset) {
        return userRepo.findByMembershipsCommunityId(communityId, PaginationUtils.toPageable(count, offset));
    }

    public List<EventEntity> getUserEvents(Long userId, int count, int offset) {
        return eventRepo.findByAuthorIdAndExpirationTimeGreaterThanEqual(
                userId, Instant.now().toString(), PaginationUtils.toPageable(count, offset));
    }

    public List<EventEntity> getStarredEvents(Long userId, int count, int offset) {
        if (count <= 0)
            return new ArrayList<>();
        Pageable pageable = PageRequest.of(offset / count, count);
        List<StarEntity> stars = starRepo.findByUserId(userId, pageable);

        return stars.stream()
                .map(StarEntity::getEvent)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateUser(Long userId, UserDTO newUserData) {
        UserEntity user = requires.requiresUser(userId);
        userMapper.updateEntity(newUserData, user);
        userRepo.save(user);
    }

    @Transactional
    public void addUser(UserDTO userDto) {
        UserEntity user = userMapper.toEntity(userDto);
        user.setId(IdGenerator.generateId());
        userRepo.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        userRepo.deleteById(userId);
    }

    public void sendEventMailToUser(Long userId, Long eventId) throws IOException {
        UserEntity user = requires.requiresUser(userId);
        EventEntity event = requires.requiresEvent(eventId);
        String htmlBase = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_template.html").getPath()));
        String eventButtonHtml = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_button_snippet.html").getPath()));
        String eventLocationHtml = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_location_snippet.html").getPath()));
        String eventTimeHtml = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_time_snippet.html").getPath()));

        String formattedCreationDate = com.planchella.shared.util.DateUtils.formatIsoDate(event.getCreationDate());

        String bodyContent = htmlBase
                .replace("{{author_name}}", user.getName())
                .replace("{{event_title}}", event.getTitle())
                .replace("{{description}}", event.getDescription())
                .replace("{{author_pic_url}}", user.getPicUrl())
                .replace("{{creation_date}}", formattedCreationDate)
                .replace("{{event_type}}", event.getEventType().toString());

        if (event.isHasLocation()) {
            eventLocationHtml = eventLocationHtml
                    .replace("{{event_location}}", event.getLatitude() + ", " + event.getLongitude());

            String mapUrl = "https://maps.geoapify.com/v1/staticmap"
                    + "?style=osm-carto"
                    + "&width=600&height=300"
                    + "&center=lonlat:" + event.getLongitude() + "," + event.getLatitude()
                    + "&zoom=15"
                    + "&marker=lonlat:" + event.getLongitude() + "," + event.getLatitude()
                    + ";color:%23ff0000;size:large"
                    + "&apiKey=" + geoapifyKey;
            eventLocationHtml = eventLocationHtml.replace("{{map_url}}", mapUrl);

            String googleMapsUrl = "https://www.google.com/maps/search/?api=1&query="
                    + String.valueOf(event.getLatitude()) + "," + String.valueOf(event.getLongitude());
            eventLocationHtml = eventLocationHtml.replace("{{google_maps_url}}", googleMapsUrl);

            bodyContent = bodyContent.replace("{{location_html}}", eventLocationHtml);
        } else {
            bodyContent = bodyContent.replace("{{location_html}}", "");
        }

        if (event.isHasTime()) {

            String formattedStart = com.planchella.shared.util.DateUtils.formatIsoDate(event.getEventStartDate());
            String formattedEnd = com.planchella.shared.util.DateUtils.formatIsoDate(event.getEventEndDate());

            eventTimeHtml = eventTimeHtml
                    .replace("{{start_date}}", formattedStart)
                    .replace("{{end_date}}", formattedEnd);

            bodyContent = bodyContent.replace("{{time_html}}", eventTimeHtml);

        } else {
            bodyContent = bodyContent.replace("{{time_html}}", "");
        }

        if (event.getCustomUrl() != null && !event.getCustomUrl().isEmpty()) {
            eventButtonHtml = eventButtonHtml.replace("{{visit_url}}", event.getCustomUrl());
            bodyContent = bodyContent.replace("{{visit_button_html}}", eventButtonHtml);
        } else {
            bodyContent = bodyContent.replace("{{visit_button_html}}", "");
        }
        try {
            String icsString = googleIntegrations.generateIcsString(event, user.getEmail());

            googleIntegrations.sendEmail(user.getEmail(), "Planchella : " + event.getTitle(), bodyContent, icsString);
        } catch (Exception e) {
            log.error("Failed to send event email to userId={}, eventId={}", userId, eventId, e);
        }
    }

}
