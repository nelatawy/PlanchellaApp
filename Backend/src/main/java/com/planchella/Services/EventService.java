package com.planchella.Services;

import com.planchella.DTOs.AttachmentDTO;
import com.planchella.DTOs.EventDTO;
import com.planchella.entities.*;
import com.planchella.enums.MembershipType;
import com.planchella.enums.VoteType;
import com.planchella.mappers.EventMapper;
import com.planchella.repositories.events.EventRepository;
import com.planchella.repositories.events.StarRepository;
import com.planchella.repositories.events.VoteRepository;
import com.planchella.repositories.users.UserRepository;
import com.planchella.utils.IdGenerator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class EventService {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private EventRepository eventRepo;

    @Autowired
    private StarRepository starRepo;

    @Autowired
    private VoteRepository voteRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private EventMapper eventMapper;

    @Autowired
    private AttachmentService attachmentService;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private CommunityService communityService;

    public EventEntity getEvent(Long eventId) {
        return eventRepo.findById(eventId).orElse(null);
    }

    @Transactional
    public void updateEvent(Long eventId, Long userId, EventDTO newEventData) {
        EventEntity event = getEvent(eventId);
        if (!userRepo.existsById(userId) || event == null || event.getAuthor() == null
                || !Objects.equals(event.getAuthor().getId(), userId)) {
            throw new IllegalArgumentException("Event doesn't exist or the user doesn't have the authority to edit it");
        }

        if (event.getAttachments() != null) {
            for (AttachmentEntity attachment : event.getAttachments()) {
                if (!attachmentService.isAcknowledged(attachment.getId()))
                    throw new IllegalArgumentException("No attachment uploaded with that attachment ID");
            }
        }
        eventMapper.updateEntity(newEventData, event);
        eventRepo.save(event);
    }

    @Transactional
    public void addEvent(EventDTO eventDto) {
        UserEntity author = userRepo.findById(eventDto.authorId).orElse(null);
        CommunityEntity community = communityService.getCommunity(eventDto.communityId);

        // Verify the author can post in the community
        if (!membershipService.canUserPostIn(author, community)) {
            throw new IllegalStateException("Author does not have permission to post in this community");
        }

        MembershipEntity membership = membershipService.getMembership(author.getId(), community.getId());
        List<AttachmentDTO> attachmentDtos = eventDto.attachments != null ? eventDto.attachments : Collections.emptyList();
        for (AttachmentDTO attachment : attachmentDtos) {
            if (!attachmentService.isAcknowledged(attachment.getId()))
                throw new IllegalArgumentException("No attachment uploaded with that attachment ID");
        }

        EventEntity event = eventMapper.toEntity(eventDto);
        event.setId(IdGenerator.generateId());
        event.setAuthor(author);
        event.setCommunity(community);
        event.setDownvoteCount(0L);
        event.setUpvoteCount(0L);
        Instant now = Instant.now();
        event.setCreationDate(now.toString());
        Instant expirationTime = membership.getType() == MembershipType.CREATOR
                ? now.plus(6, ChronoUnit.DAYS)
                : now.plus(3, ChronoUnit.DAYS);
        event.setExpirationTime(expirationTime.toString());
        event.setHasTime(event.getEventStartDate() != null || event.getEventEndDate() != null);

        if (!event.isHasLocation()) {
            event.setLatitude(null);
            event.setLongitude(null);
        }

        List<AttachmentEntity> attachmentEntities = attachmentDtos.stream()
                .map(att -> {
                    AttachmentEntity entity = entityManager.getReference(AttachmentEntity.class, att.getId());
                    entity.setEvent(event);
                    return entity;
                })
                .toList();
        event.setAttachments(new ArrayList<>(attachmentEntities));

        eventRepo.save(event);
    }

    @Transactional
    public void deleteEvent(Long eventId, Long userId) {
        EventEntity event = getEvent(eventId);
        if (!userRepo.existsById(userId) || event == null || event.getAuthor() == null
                || !Objects.equals(event.getAuthor().getId(), userId)) {
            throw new IllegalArgumentException(
                    "Event doesn't exist or the user doesn't have the authority to delete it");
        }
        eventRepo.deleteById(eventId);
    }

    @Transactional
    public void toggleStarEvent(Long eventId, Long userId) {
        EventEntity event = getEvent(eventId);
        if (!userRepo.existsById(userId) || event == null) {
            throw new IllegalArgumentException("Event or User doesn't exist");
        }

        Optional<StarEntity> existingStar = starRepo.findByUserIdAndEventId(userId, eventId);
        if (existingStar.isPresent()) {
            starRepo.deleteByUserIdAndEventId(userId, eventId);
        } else {
            StarEntity star = new StarEntity();
            star.setUser(entityManager.getReference(UserEntity.class, userId));
            star.setEvent(entityManager.getReference(EventEntity.class, eventId));
            starRepo.save(star);
        }
    }

    @Transactional
    public void voteEvent(Long userId, Long eventId, VoteType voteType) {
        EventEntity event = getEvent(eventId);
        if (!userRepo.existsById(userId) || event == null) {
            throw new IllegalArgumentException("Event or User doesn't exist");
        }

        Optional<VoteEntity> existingVote = voteRepo.findByUserIdAndEventId(userId, eventId);
        if (existingVote.isPresent()) {
            VoteEntity vote = existingVote.get();
            if (vote.getVoteType() == voteType) {
                return;
            }

            if (vote.getVoteType() == VoteType.UPVOTE) {
                event.setUpvoteCount(event.getUpvoteCount() - 1);
            } else {
                event.setDownvoteCount(event.getDownvoteCount() - 1);
            }
            vote.setVoteType(voteType);
            voteRepo.save(vote);
        } else {
            VoteEntity vote = new VoteEntity();
            vote.setUser(entityManager.getReference(UserEntity.class, userId));
            vote.setEvent(entityManager.getReference(EventEntity.class, eventId));
            vote.setVoteType(voteType);
            voteRepo.save(vote);
        }

        if (voteType == VoteType.UPVOTE) {
            event.setUpvoteCount(event.getUpvoteCount() + 1);
        } else {
            event.setDownvoteCount(event.getDownvoteCount() + 1);
        }
        eventRepo.save(event);
    }

    @Transactional
    public void removeVoteEvent(Long userId, Long eventId) {
        EventEntity event = getEvent(eventId);
        if (!userRepo.existsById(userId) || event == null) {
            throw new IllegalArgumentException("Event or User doesn't exist");
        }

        Optional<VoteEntity> existingVote = voteRepo.findByUserIdAndEventId(userId, eventId);
        if (existingVote.isPresent()) {
            VoteEntity vote = existingVote.get();
            if (vote.getVoteType() == VoteType.UPVOTE) {
                event.setUpvoteCount(event.getUpvoteCount() - 1);
            } else {
                event.setDownvoteCount(event.getDownvoteCount() - 1);
            }
            voteRepo.deleteByUserIdAndEventId(userId, eventId);
            eventRepo.save(event);
        }
    }

}
