package com.example.booking.controller;

import com.example.booking.dto.*;
import com.example.booking.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    private final ResourceService s;

    public ResourceController(ResourceService x) {
        s = x;
    }

    @GetMapping
    public List<ResourceResponse> all() {
        return s.all();
    }

    @GetMapping("/{id}")
    public ResourceResponse one(@PathVariable Long id) {
        return s.one(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ResourceResponse> create(@Valid @RequestBody ResourceRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(s.create(r));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResourceResponse update(@PathVariable Long id, @Valid @RequestBody ResourceRequest r) {
        return s.update(id, r);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        s.delete(id);
    }
}
