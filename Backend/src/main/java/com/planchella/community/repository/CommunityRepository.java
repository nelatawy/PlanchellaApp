package com.planchella.community.repository;

import com.planchella.community.entity.CommunityEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunityRepository extends JpaRepository<CommunityEntity, Long> {
    List<CommunityEntity> findByMembershipsUserId(Long userId, Pageable pageable);

    List<CommunityEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
