package com.planchella.event.service;

import com.planchella.event.dto.EventDTO;
import com.planchella.event.entity.EventEntity;
import com.planchella.event.entity.VoteEntity;
import com.planchella.event.enums.VoteType;
import com.planchella.event.mapper.EventMapper;
import com.planchella.event.repository.StarRepository;
import com.planchella.event.repository.VoteRepository;
import com.planchella.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserSpecificEventService {

    @Autowired
    private StarRepository starRepo;

    @Autowired
    private VoteRepository voteRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private EventMapper eventMapper;

    public EventDTO enrichEventForUser(EventEntity event, Long userId) {
        if (event == null) {
            return null;
        }
        return enrichEventsForUser(List.of(event), userId).getFirst();
    }

    public List<EventDTO> enrichEventsForUser(List<EventEntity> events, Long userId) {
        if (events == null || events.isEmpty()) {
            return List.of();
        }
        if (userId == null || !userRepo.existsById(userId)) {
            return events.stream().map(eventMapper::toDto).toList();
        }

        List<Long> eventIds = events.stream().map(EventEntity::getId).toList();
        Set<Long> starredEventIds = starRepo.findByUserIdAndEventIdIn(userId, eventIds).stream()
                .map(star -> star.getEvent().getId())
                .collect(Collectors.toSet());
        Map<Long, VoteType> votesByEventId = voteRepo.findByUserIdAndEventIdIn(userId, eventIds).stream()
                .collect(Collectors.toMap(
                        vote -> vote.getEvent().getId(),
                        VoteEntity::getVoteType,
                        (existing, replacement) -> replacement));

        return events.stream().map(event -> {
            EventDTO dto = eventMapper.toDto(event);
            dto.isStarred = starredEventIds.contains(event.getId());
            dto.voteType = votesByEventId.getOrDefault(event.getId(), VoteType.NONE);
            return dto;
        }).toList();
    }

    public boolean isVoted(Long userId, Long eventId, VoteType voteType) {
        if (!userRepo.existsById(userId)) {
            return false;
        }
        Optional<VoteEntity> existingVote = voteRepo.findByUserIdAndEventId(userId, eventId);
        return existingVote.isPresent() && existingVote.get().getVoteType() == voteType;
    }

    public boolean isStarred(Long userId, Long eventId) {
        if (!userRepo.existsById(userId)) {
            return false;
        }
        return starRepo.findByUserIdAndEventId(userId, eventId).isPresent();
    }
}
