package com.planchella.Services;

import com.planchella.domain.Event;
import com.planchella.domain.User;
import com.planchella.entities.StarEntity;
import com.planchella.mappers.EventMapper;
import com.planchella.mappers.UserMapper;
import com.planchella.repositories.events.EventRepository;
import com.planchella.repositories.events.StarRepository;
import com.planchella.repositories.users.UserRepository;
import com.planchella.utils.IdGenerator;
import com.planchella.utils.PaginationUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
    private GoogleIntegrations googleIntegrations;

    public User getUser(Long userId) {
        return userRepo.findById(userId)
                .map(UserMapper::entityToDomain)
                .orElse(null);
    }

    public List<User> getUsers(Long communityId, int count, int offset) {
        return userRepo.findByMembershipsCommunityId(communityId, PaginationUtils.toPageable(count, offset))
                .stream()
                .map(UserMapper::entityToDomain)
                .collect(Collectors.toList());
    }

    public List<Event> getUserEvents(Long userId, int count, int offset) {
        return eventRepo.findByAuthorIdAndExpirationTimeGreaterThanEqual(
                        userId, Instant.now().toString(), PaginationUtils.toPageable(count, offset))
                .stream()
                .map(EventMapper::entityToDomain)
                .collect(Collectors.toList());
    }

    public List<Event> getStarredEvents(Long userId, int count, int offset) {
        if (count <= 0)
            return new ArrayList<>();
        Pageable pageable = PageRequest.of(offset / count, count);
        List<StarEntity> stars = starRepo.findByUserId(userId, pageable);

        return stars.stream()
                .map(star -> EventMapper.entityToDomain(star.getEvent()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateUser(Long userId, User newUserData) {
        User user = getUser(userId);
        if (user != null) {
            user.updateByDelta(newUserData);
            userRepo.save(UserMapper.domainToEntity(user));
        }
    }

    @Transactional
    public void addUser(User user) {
        user.setId(IdGenerator.generateId());
        userRepo.save(UserMapper.domainToEntity(user));
    }

    @Transactional
    public void deleteUser(Long userId) {
        userRepo.deleteById(userId);
    }

    public void sendEventMailToUser(Long userId, Long eventId) throws IOException {
        User user = getUser(userId);
        Event event = eventRepo.findById(eventId).map(EventMapper::entityToDomain).orElse(null);
        String htmlBase = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_template.html").getPath()));
        String eventButtonHtml = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_button_snippet.html").getPath()));
        String eventLocationHtml = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_location_snippet.html").getPath()));
        String eventTimeHtml = Files
                .readString(Path.of(ClassLoader.getSystemResource("static/email_time_snippet.html").getPath()));

        String geoapifyKey = "ec4ccd53f12b439f8a36fb6fe8b739a5";
        String formattedCreationDate = com.planchella.utils.DateUtils.formatIsoDate(event.getCreationDate());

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

            String formattedStart = com.planchella.utils.DateUtils.formatIsoDate(event.getEventStartDate());
            String formattedEnd = com.planchella.utils.DateUtils.formatIsoDate(event.getEventEndDate());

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
            System.err.println(e.getMessage());
        }
    }

}
