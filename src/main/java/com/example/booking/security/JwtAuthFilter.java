package com.example.booking.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final CustomUserDetailsService users;

    public JwtAuthFilter(JwtService j, CustomUserDetailsService u) {
        jwt = j;
        users = u;
    }

    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) {
            String t = h.substring(7);
            if (jwt.valid(t)) {
                try {
                    String u = jwt.extractUsername(t);
                    UserDetails d = users.loadUserByUsername(u);
                    var a = new UsernamePasswordAuthenticationToken(d, null, d.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(a);
                } catch (Exception ignored) {
                }
            }
        }
        chain.doFilter(req, res);
    }
}
