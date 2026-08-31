package com.example.booking.controller;

import com.example.booking.dto.*;
import com.example.booking.entity.ReservationStatus;
import com.example.booking.service.ReservationService;
import jakarta.validation.Valid;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService s;

    public ReservationController(ReservationService x) {
        s = x;
    }


    @GetMapping
    public Page<ReservationResponse> search(
            Authentication a,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {

        boolean admin = a.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));

        return s.search(
                a.getName(),
                admin,
                status,
                minPrice,
                maxPrice,
                page,
                size,
                sort
        );
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            Authentication a,
            @Valid @RequestBody ReservationRequest r) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(s.createUser(a.getName(), r));
    }


    @GetMapping("/{id}")
    public ReservationResponse getById(
            Authentication a,
            @PathVariable Long id) {

        boolean admin = a.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));

        return s.getById(
                id,
                a.getName(),
                admin
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin")
    public ResponseEntity<ReservationResponse> createAdmin(
            @Valid @RequestBody ReservationAdminRequest r) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(s.createAdmin(r));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/admin")
    public ReservationResponse updateAdmin(
            @PathVariable Long id,
            @Valid @RequestBody ReservationAdminRequest r) {

        return s.updateAdmin(id, r);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/admin")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAdmin(@PathVariable Long id) {

        s.deleteAdmin(id);
    }
}