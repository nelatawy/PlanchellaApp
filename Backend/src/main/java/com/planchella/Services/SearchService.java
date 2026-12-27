package com.planchella.Services;

import com.planchella.domain.Community;
import com.planchella.domain.Event;
import com.planchella.domain.User;
import com.planchella.mappers.CommunityMapper;
import com.planchella.mappers.EventMapper;
import com.planchella.mappers.UserMapper;
import com.planchella.repositories.communities.CommunityRepository;
import com.planchella.repositories.events.EventRepository;
import com.planchella.repositories.users.UserRepository;
import com.planchella.utils.PaginationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SearchService {

    @Autowired
    EventRepository eventRepo;

    @Autowired
    CommunityRepository communityRepo;

    @Autowired
    UserRepository userRepo;

    public List<Event> searchEvents(String searchTerm, int count, int offset) {
        return eventRepo.findByTitleContainingIgnoreCaseAndExpirationTimeGreaterThanEqual(
                        searchTerm, Instant.now().toString(), PaginationUtils.toPageable(count, offset))
                .stream()
                .map(EventMapper::entityToDomain)
                .toList();
    }

    public List<Community> searchCommunity(String searchTerm, int count, int offset) {
        return communityRepo.findByNameContainingIgnoreCase(
                        searchTerm, PaginationUtils.toPageable(count, offset))
                .stream()
                .map(CommunityMapper::entityToDomain)
                .toList();
    }

    public List<Event> searchEventsInCommunity(String searchTerm, Long communityId, int count, int offset) {
        return eventRepo.findByTitleContainingIgnoreCaseAndCommunityIdAndExpirationTimeGreaterThanEqual(
                        searchTerm, communityId, Instant.now().toString(), PaginationUtils.toPageable(count, offset))
                .stream()
                .map(EventMapper::entityToDomain)
                .toList();
    }

    public List<User> searchUser(String searchTerm, int count, int offset) {
        return userRepo.findByNameContainingIgnoreCase(
                        searchTerm, PaginationUtils.toPageable(count, offset))
                .stream()
                .map(UserMapper::entityToDomain)
                .toList();
    }
}
