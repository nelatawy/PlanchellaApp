package com.planchella.Services;

import com.planchella.entities.CommunityEntity;
import com.planchella.entities.EventEntity;
import com.planchella.entities.UserEntity;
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

    public List<EventEntity> searchEvents(String searchTerm, int count, int offset) {
        return eventRepo.findByTitleContainingIgnoreCaseAndExpirationTimeGreaterThanEqual(
                searchTerm, Instant.now().toString(), PaginationUtils.toPageable(count, offset));
    }

    public List<CommunityEntity> searchCommunity(String searchTerm, int count, int offset) {
        return communityRepo.findByNameContainingIgnoreCase(
                searchTerm, PaginationUtils.toPageable(count, offset));
    }

    public List<EventEntity> searchEventsInCommunity(String searchTerm, Long communityId, int count, int offset) {
        return eventRepo.findByTitleContainingIgnoreCaseAndCommunityIdAndExpirationTimeGreaterThanEqual(
                searchTerm, communityId, Instant.now().toString(), PaginationUtils.toPageable(count, offset));
    }

    public List<UserEntity> searchUser(String searchTerm, int count, int offset) {
        return userRepo.findByNameContainingIgnoreCase(
                searchTerm, PaginationUtils.toPageable(count, offset));
    }
}
