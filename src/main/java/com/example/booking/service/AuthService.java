package com.example.booking.service;

import com.example.booking.dto.*;
import com.example.booking.repository.UserRepository;
import com.example.booking.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager auth;
    private final UserRepository users;
    private final JwtService jwt;

    public AuthService(AuthenticationManager a, UserRepository u, JwtService j) {
        auth = a;
        users = u;
        jwt = j;
    }

    public LoginResponse login(LoginRequest r) {
        auth.authenticate(new UsernamePasswordAuthenticationToken(r.username(), r.password()));
        var u = users.findByUsername(r.username()).orElseThrow();
        return new LoginResponse(jwt.generate(u.getUsername(), u.getRole().name()), u.getUsername(), u.getRole().name());
    }
}
