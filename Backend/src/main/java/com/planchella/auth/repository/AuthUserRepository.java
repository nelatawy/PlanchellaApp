package com.planchella.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.planchella.auth.entity.AuthUserEntity;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUserEntity, Long> {
    AuthUserEntity findByUsername(String username);

    AuthUserEntity findByProviderId(String providerId);

    AuthUserEntity findByEmail(String email);

    AuthUserEntity findByUserId(Long userId);

}
