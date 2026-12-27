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
import java.util.Optional;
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
        EventDTO eventDTO = eventMapper.toDto(event);
        if (userId != null) {
            eventDTO.isStarred = isStarred(userId, event.getId());
            eventDTO.isUpvoted = isVoted(userId, event.getId(), VoteType.UPVOTE);
            eventDTO.isDownVoted = isVoted(userId, event.getId(), VoteType.DOWNVOTE);
        }
        return eventDTO;
    }

    public List<EventDTO> enrichEventsForUser(List<EventEntity> events, Long userId) {
        return events.stream()
                .map(event -> enrichEventForUser(event, userId))
                .collect(Collectors.toList());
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
