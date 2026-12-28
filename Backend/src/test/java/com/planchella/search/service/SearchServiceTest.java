package com.planchella.search.service;

import com.planchella.community.repository.CommunityRepository;
import com.planchella.event.repository.EventRepository;
import com.planchella.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private EventRepository eventRepo;
    @Mock
    private CommunityRepository communityRepo;
    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private SearchService service;

    @Test
    void searchMethodsDelegateWithPageable() {
        when(eventRepo.findByTitleContainingIgnoreCaseAndExpirationTimeGreaterThanEqual(any(), any(), any()))
                .thenReturn(List.of());
        when(communityRepo.findByNameContainingIgnoreCase(any(), any())).thenReturn(List.of());
        when(userRepo.findByNameContainingIgnoreCase(any(), any())).thenReturn(List.of());

        service.searchEvents("hack", 10, 20);
        service.searchCommunity("cs", 5, 0);
        service.searchUser("ali", 5, 0);

        verify(eventRepo).findByTitleContainingIgnoreCaseAndExpirationTimeGreaterThanEqual(
                eq("hack"), anyString(), eq(PageRequest.of(2, 10)));
        verify(communityRepo).findByNameContainingIgnoreCase("cs", PageRequest.of(0, 5));
        verify(userRepo).findByNameContainingIgnoreCase("ali", PageRequest.of(0, 5));
    }
}
