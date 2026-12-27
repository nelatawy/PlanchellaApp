package com.planchella.auth.service;

import com.planchella.user.entity.UserEntity;
import com.planchella.auth.enums.AuthProvider;
import com.planchella.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.Map;

import com.planchella.auth.entity.AuthUserEntity;
import com.planchella.auth.repository.AuthUserRepository;
import com.planchella.shared.exception.ApiException;
import com.planchella.shared.util.IdGenerator;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

@Service
public class AuthUserService {

    @Autowired
    private JWTService jwtService;

    @Autowired
    AuthenticationManager authManager;

    @Autowired
    private AuthUserRepository authRepo;

    @Autowired
    private UserRepository userRepo;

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
    public AuthUserEntity register(AuthUserEntity authData) {
        System.out.println("Lord have mercy");
        System.out.println("=== REGISTRATION START ===");
        System.out.println("Username: " + authData.getUsername());
        System.out.println("Email: " + authData.getEmail());

        UserEntity userData = new UserEntity();
        userData.setName(authData.getUsername());

        userData.setAccountUrl("http://localhost:4200/account/" + authData.getUsername()); // We should let the frontend
                                                                                           // not accept any spaces in
                                                                                           // the username
        userData.setPicUrl("https://ui-avatars.com/api/?name=" + authData.getUsername());

        userData.setEmail(authData.getEmail());

        // Generate and set ID for the UserEntity
        userData.setId(IdGenerator.generateId());

        Long id = userRepo.save(userData).getId();
        System.out.println("User saved with ID: " + id);

        // modify the data inside authData and return it
        authData.setId(IdGenerator.generateId()); // Generate ID for AuthUserEntity
        authData.setPassword(encoder.encode(authData.getPassword()));
        authData.setProvider(AuthProvider.LOCAL);
        authData.setProviderId(null);
        authData.setUserId(id);

        authRepo.save(authData);
        System.out.println("AuthUser saved - username: " + authData.getUsername());
        System.out.println("=== REGISTRATION END ===");
        return authData;
    }

    @Transactional(readOnly = true)
    public Map<String, String> verify(AuthUserEntity user) {
        Authentication authentication = authManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));

        if (authentication.isAuthenticated()) {
            AuthUserEntity fullAuthUser = authRepo.findByUsername(user.getUsername());
            Map<String, String> result = new java.util.HashMap<>();
            // Use userId as the universal identifier for JWT sub claim
            result.put("token", jwtService.generateToken(String.valueOf(fullAuthUser.getUserId())));

            if (fullAuthUser != null) {
                result.put("userId", String.valueOf(fullAuthUser.getUserId()));
            }

            return result;
        } else {
            return Collections.emptyMap();
        }
    }

    @Transactional
    public Map<String, String> verifyGoogleAuth(String token) {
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

            Map<String, String> result = new java.util.HashMap<>();
            result.put("token", jwtService.generateToken(String.valueOf(authUserData.getUserId())));
            result.put("userId", String.valueOf(authUserData.getUserId()));
            return result;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Email is not verified or doesn't match");
    }

    @Transactional
    public String registerGoogleAuth(String token) {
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

        // Generate token using userId as the subject
        return jwtService.generateToken(String.valueOf(id));

    }
}
