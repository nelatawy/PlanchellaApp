package com.planchella.event.repository;

import com.planchella.event.entity.EventEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {
    List<EventEntity> findByCommunityIdAndExpirationTimeGreaterThanEqual(
            Long communityId, String expirationTime, Pageable pageable);

    List<EventEntity> findByAuthorIdAndExpirationTimeGreaterThanEqual(
            Long authorId, String expirationTime, Pageable pageable);

    List<EventEntity> findByTitleContainingIgnoreCaseAndExpirationTimeGreaterThanEqual(
            String title, String expirationTime, Pageable pageable);

    List<EventEntity> findByTitleContainingIgnoreCaseAndCommunityIdAndExpirationTimeGreaterThanEqual(
            String title, Long communityId, String expirationTime, Pageable pageable);
}
