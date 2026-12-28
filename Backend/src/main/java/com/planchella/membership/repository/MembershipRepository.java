package com.planchella.membership.repository;

import com.planchella.membership.entity.MembershipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<MembershipEntity, Long> {
    Optional<MembershipEntity> findFirstByUserIdAndCommunityId(Long userId, Long communityId);

    List<MembershipEntity> findByUserId(Long userId);

    List<MembershipEntity> findByCommunityId(Long communityId);
}
