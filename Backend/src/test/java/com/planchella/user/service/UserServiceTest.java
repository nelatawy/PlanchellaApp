package com.planchella.user.service;

import com.planchella.event.entity.EventEntity;
import com.planchella.event.entity.StarEntity;
import com.planchella.event.repository.EventRepository;
import com.planchella.event.repository.StarRepository;
import com.planchella.shared.util.Requires;
import com.planchella.user.dto.UserDTO;
import com.planchella.user.entity.UserEntity;
import com.planchella.user.mapper.UserMapper;
import com.planchella.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepo;
    @Mock
    private StarRepository starRepo;
    @Mock
    private EventRepository eventRepo;
    @Mock
    private GoogleIntegrations googleIntegrations;
    @Mock
    private Requires requires;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(
                userRepo, starRepo, eventRepo, Mappers.getMapper(UserMapper.class), googleIntegrations, requires);
    }

    @Test
    void getStarredEventsUnwrapsStarEntities() {
        EventEntity event = new EventEntity();
        event.setId(5L);
        when(starRepo.findByUserId(1L, PageRequest.of(0, 10)))
                .thenReturn(List.of(new StarEntity(new UserEntity(), event)));

        List<EventEntity> result = service.getStarredEvents(1L, 10, 0);

        assertEquals(1, result.size());
        assertEquals(5L, result.getFirst().getId());
    }

    @Test
    void updateUserAppliesNonNullFieldsAndSaves() {
        UserEntity existing = new UserEntity(1L, "old.png", "Old", "old-url");
        UserDTO patch = new UserDTO();
        patch.setName("New");

        when(requires.requiresUser(1L)).thenReturn(existing);

        service.updateUser(1L, patch);

        assertEquals("New", existing.getName());
        assertEquals("old.png", existing.getPicUrl());
        verify(userRepo).save(existing);
    }
}
