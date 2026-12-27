package com.planchella.search.service;

import com.planchella.community.entity.CommunityEntity;
import com.planchella.event.entity.EventEntity;
import com.planchella.user.entity.UserEntity;
import com.planchella.community.repository.CommunityRepository;
import com.planchella.event.repository.EventRepository;
import com.planchella.user.repository.UserRepository;
import com.planchella.shared.util.PaginationUtils;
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
