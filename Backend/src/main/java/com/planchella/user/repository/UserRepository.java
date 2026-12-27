package com.planchella.user.repository;

import com.planchella.user.entity.UserEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    List<UserEntity> findByMembershipsCommunityId(Long communityId, Pageable pageable);

    List<UserEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
