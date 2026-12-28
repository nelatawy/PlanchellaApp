package com.planchella.auth.service;

import com.planchella.user.entity.UserEntity;
import com.planchella.auth.enums.AuthProvider;
import com.planchella.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import java.util.Collections;

import com.planchella.auth.dto.AuthRequest;
import com.planchella.auth.dto.TokenResponse;
import com.planchella.auth.entity.AuthUserEntity;
import com.planchella.auth.repository.AuthUserRepository;
import com.planchella.auth.security.UserPrincipal;
import com.planchella.shared.exception.ApiException;
import com.planchella.shared.util.IdGenerator;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthUserService {
    private final JWTService jwtService;
    private final AuthenticationManager authManager;
    private final AuthUserRepository authRepo;
    private final UserRepository userRepo;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    private GoogleIdTokenVerifier verifier;

    @PostConstruct
    void initVerifier() {
        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(clientId))
                .build();
    }

    @Transactional
    public TokenResponse register(AuthRequest request) {
        log.debug("Registering user username={}, email={}", request.username(), request.email());

        UserEntity userData = new UserEntity();
        userData.setName(request.username());
        userData.setAccountUrl("http://localhost:4200/account/" + request.username());
        userData.setPicUrl("https://ui-avatars.com/api/?name=" + request.username());
        userData.setEmail(request.email());
        userData.setId(IdGenerator.generateId());

        Long id = userRepo.save(userData).getId();
        log.debug("User saved with ID: {}", id);

        AuthUserEntity authData = new AuthUserEntity();
        authData.setId(IdGenerator.generateId());
        authData.setUsername(request.username());
        authData.setEmail(request.email());
        authData.setPassword(encoder.encode(request.password()));
        authData.setProvider(AuthProvider.LOCAL);
        authData.setProviderId(null);
        authData.setUserId(id);

        authRepo.save(authData);
        log.debug("AuthUser saved username={}", authData.getUsername());
        return new TokenResponse(jwtService.generateToken(String.valueOf(id)), String.valueOf(id));
    }

    @Transactional(readOnly = true)
    public TokenResponse verify(AuthRequest request) {
        Authentication authentication = authManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        if (!authentication.isAuthenticated()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String userId = String.valueOf(principal.getUserId());
        return new TokenResponse(jwtService.generateToken(userId), userId);
    }

    @Transactional
    public TokenResponse verifyGoogleAuth(String token) {
        GoogleIdToken idToken;
        try {
            idToken = verifier.verify(token);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
        }

        if (idToken == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Null token provided for Google Auth");
        }

        GoogleIdToken.Payload payload = idToken.getPayload();
        String googleId = payload.getSubject();
        String email = payload.getEmail();
        String name = (String) payload.get("name");
        String picture = (String) payload.get("picture");
        Boolean emailVerified = payload.getEmailVerified();

        AuthUserEntity authUserData = authRepo.findByProviderId(googleId);
        if (authUserData == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "User not found with this Google token");
        }

        if (authUserData.getProviderId().equals(googleId) && Boolean.TRUE.equals(emailVerified)) {
            UserEntity userData = userRepo.findById(authUserData.getUserId()).orElse(null);
            if (userData != null) {
                userData.setEmail(email);
                userData.setName(name);
                userData.setPicUrl(picture);
            }

            String userId = String.valueOf(authUserData.getUserId());
            return new TokenResponse(jwtService.generateToken(userId), userId);
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Email is not verified or doesn't match");
    }

    @Transactional
    public TokenResponse registerGoogleAuth(String token) {
        GoogleIdToken idToken;
        try {
            idToken = verifier.verify(token);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid Google token");
        }

        if (idToken == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Null token provided for Google Auth");
        }

        GoogleIdToken.Payload payload = idToken.getPayload();
        String googleId = payload.getSubject();
        String email = payload.getEmail();
        String name = (String) payload.get("name");
        String picture = (String) payload.get("picture");
        Boolean emailVerified = payload.getEmailVerified();

        AuthUserEntity authUser = authRepo.findByProviderId(googleId);
        if (authUser != null) {
            throw new ApiException(HttpStatus.CONFLICT, "User already exists, can't register");
        }

        if (!Boolean.TRUE.equals(emailVerified)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email is not verified");
        }

        UserEntity userData = new UserEntity();
        userData.setEmail(email);
        userData.setName(name);
        userData.setPicUrl(picture);
        userData.setId(IdGenerator.generateId()); // Generate ID for User
        Long id = userRepo.save(userData).getId();

        AuthUserEntity authUserData = new AuthUserEntity();
        authUserData.setId(IdGenerator.generateId()); // Generate ID for AuthUserEntity
        authUserData.setPassword(null);
        authUserData.setEmail(email);
        // Keep the original display name as the username
        authUserData.setUsername(name);
        authUserData.setProvider(AuthProvider.GOOGLE);
        authUserData.setProviderId(googleId);
        authUserData.setUserId(id);

        authRepo.save(authUserData);

        String userId = String.valueOf(id);
        return new TokenResponse(jwtService.generateToken(userId), userId);
    }
}
