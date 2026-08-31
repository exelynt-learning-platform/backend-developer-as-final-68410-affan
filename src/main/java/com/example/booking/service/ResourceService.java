package com.example.booking.service;

import com.example.booking.dto.*;
import com.example.booking.entity.Resource;
import com.example.booking.exception.ApiException;
import com.example.booking.repository.ResourceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ResourceService {
    private final ResourceRepository repo;

    public ResourceService(ResourceRepository r) {
        repo = r;
    }

    private Resource get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resource not found"));
    }

    private ResourceResponse out(Resource r) {
        return new ResourceResponse(r.getId(), r.getName(), r.getDescription(), r.getPrice(), r.isAvailable());
    }

    public List<ResourceResponse> all() {
        return repo.findAll().stream().map(this::out).toList();
    }

    public ResourceResponse one(Long id) {
        return out(get(id));
    }

    public ResourceResponse create(ResourceRequest x) {
        Resource r = new Resource();
        apply(r, x);
        return out(repo.save(r));
    }

    public ResourceResponse update(Long id, ResourceRequest x) {
        Resource r = get(id);
        apply(r, x);
        return out(repo.save(r));
    }

    public void delete(Long id) {
        repo.delete(get(id));
    }

    private void apply(Resource r, ResourceRequest x) {
        r.setName(x.name());
        r.setDescription(x.description());
        r.setPrice(x.price());
        r.setAvailable(x.available() == null || x.available());
    }

    public Resource entity(Long id) {
        return get(id);
    }
}
