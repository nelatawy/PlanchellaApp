package com.planchella.auth.controller;

import com.planchella.auth.dto.AuthRequest;
import com.planchella.auth.dto.TokenResponse;
import com.planchella.auth.service.AuthUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/account")
@CrossOrigin(origins = "http://localhost:4200/")
public class AuthUserController {
    @Autowired
    private AuthUserService service;

    @PostMapping("/register")
    public TokenResponse register(@RequestBody AuthRequest user) {
        return service.register(user);
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody AuthRequest user) {
        return service.verify(user);
    }

    @PostMapping("/auth/google/register")
    public TokenResponse handleGoogleAuthRegister(@RequestBody String token) {
        return service.registerGoogleAuth(token);
    }

    @PostMapping("/auth/google/login")
    public TokenResponse handleGoogleAuthLogin(@RequestBody String token) {
        return service.verifyGoogleAuth(token);
    }
}
