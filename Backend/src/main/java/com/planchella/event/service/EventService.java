package com.planchella.event.service;

import com.planchella.attachment.service.AttachmentService;
import com.planchella.community.service.CommunityService;
import com.planchella.membership.service.MembershipService;

import com.planchella.attachment.dto.AttachmentDTO;
import com.planchella.event.dto.EventDTO;
import com.planchella.attachment.entity.AttachmentEntity;
import com.planchella.auth.entity.AuthUserEntity;
import com.planchella.community.entity.CommunityEntity;
import com.planchella.event.entity.EventEntity;
import com.planchella.membership.entity.MembershipEntity;
import com.planchella.event.entity.StarEntity;
import com.planchella.user.entity.UserEntity;
import com.planchella.event.entity.VoteEntity;
import com.planchella.membership.enums.MembershipType;
import com.planchella.event.enums.VoteType;
import com.planchella.event.mapper.EventMapper;
import com.planchella.event.repository.EventRepository;
import com.planchella.event.repository.StarRepository;
import com.planchella.event.repository.VoteRepository;
import com.planchella.user.repository.UserRepository;
import com.planchella.shared.exception.ApiException;
import com.planchella.shared.util.IdGenerator;
import com.planchella.shared.util.Requires;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
    private Requires requires;

    public EventEntity getEvent(Long eventId) {
        return requires.requiresEvent(eventId);
    }

    @Transactional
    public void updateEvent(Long eventId, Long userId, EventDTO newEventData) {
        requires.requiresUserExists(userId);
        EventEntity event = requires.requiresEvent(eventId);
        if (event.getAuthor() == null || !Objects.equals(event.getAuthor().getId(), userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "User doesn't have the authority to edit this event");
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
        UserEntity author = requires.requiresUser(eventDto.authorId);
        CommunityEntity community = requires.requiresCommunity(eventDto.communityId);

        // Verify the author can post in the community
        if (!membershipService.canUserPostIn(author, community)) {
            throw new IllegalStateException("Author does not have permission to post in this community");
        }

        MembershipEntity membership = requires.requiresMembership(author.getId(), community.getId());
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
        requires.requiresUserExists(userId);
        EventEntity event = requires.requiresEvent(eventId);
        if (event.getAuthor() == null || !Objects.equals(event.getAuthor().getId(), userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "User doesn't have the authority to delete this event");
        }
        eventRepo.deleteById(eventId);
    }

    @Transactional
    public void toggleStarEvent(Long eventId, Long userId) {
        requires.requiresUserExists(userId);
        requires.requiresEvent(eventId);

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
        if (voteType == null || voteType == VoteType.NONE) {
            throw new IllegalArgumentException("VoteType must be UPVOTE or DOWNVOTE");
        }
        requires.requiresUserExists(userId);
        EventEntity event = requires.requiresEvent(eventId);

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
        requires.requiresUserExists(userId);
        EventEntity event = requires.requiresEvent(eventId);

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
