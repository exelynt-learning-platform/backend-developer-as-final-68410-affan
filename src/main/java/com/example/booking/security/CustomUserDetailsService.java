package com.example.booking.security;

import com.example.booking.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository repo;

    public CustomUserDetailsService(UserRepository r) {
        repo = r;
    }

    public UserDetails loadUserByUsername(String u) {
        var x = repo.findByUsername(u).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return User.withUsername(x.getUsername()).password(x.getPassword()).roles(x.getRole().name()).build();
    }
}
