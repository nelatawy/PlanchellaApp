package com.planchella.user.repository;

import com.planchella.user.entity.UserEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    @Query("select m.user from MembershipEntity m where m.community.id = :communityId")
    List<UserEntity> findByCommunityId(@Param("communityId") Long communityId, Pageable pageable);

    List<UserEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
