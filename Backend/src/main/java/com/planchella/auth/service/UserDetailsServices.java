package com.planchella.auth.service;

import com.planchella.auth.entity.AuthUserEntity;
import com.planchella.auth.security.UserPrincipal;
import com.planchella.auth.repository.AuthUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServices implements UserDetailsService {
    private final AuthUserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        AuthUserEntity user = userRepo.findByUsername(identifier);
        if (user == null) {
            user = userRepo.findByEmail(identifier);
        }
        if (user != null) {
            return new UserPrincipal(user);
        }
        throw new UsernameNotFoundException(identifier + " not found");
    }
}
