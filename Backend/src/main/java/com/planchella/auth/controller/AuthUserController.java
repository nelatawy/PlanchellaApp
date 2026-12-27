package com.planchella.auth.controller;

import com.planchella.auth.entity.AuthUserEntity;
import com.planchella.auth.service.AuthUserService;
import com.planchella.shared.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/account")
@CrossOrigin(origins = "http://localhost:4200/")
public class AuthUserController {
    @Autowired
    private AuthUserService service;

    @PostMapping("/register")
    public AuthUserEntity register(@RequestBody AuthUserEntity user) {
        return service.register(user);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody AuthUserEntity user) {
        return service.verify(user);
    }

    @PostMapping("/auth/google/register")
    public String handleGoogleAuthRegister(@RequestBody String token) throws Exception {
        return service.registerGoogleAuth(token);
    }

    @PostMapping("/auth/google/login")
    public Map<String, String> handleGoogleAuthLogin(@RequestBody String token) {
        try {
            return service.verifyGoogleAuth(token);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }
}
