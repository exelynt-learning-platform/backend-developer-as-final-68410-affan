package com.example.booking.service;

import com.example.booking.dto.*;
import com.example.booking.entity.*;
import com.example.booking.exception.ApiException;
import com.example.booking.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.Set;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Service
public class ReservationService {
    private final ReservationRepository rr;
    private final ResourceRepository resources;
    private final UserRepository users;

    public ReservationService(ReservationRepository r, ResourceRepository rs, UserRepository u) {
        rr = r;
        resources = rs;
        users = u;
    }

    private Reservation get(Long id) {
        return rr.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    private AppUser user(String username) {
        return users.findByUsername(username).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private void times(LocalDateTime s, LocalDateTime e) {
        if (!e.isAfter(s)) throw new ApiException(HttpStatus.BAD_REQUEST, "endTime must be after startTime");
    }

    private ReservationResponse out(Reservation r) {
        return new ReservationResponse(r.getId(), r.getResource().getId(), r.getResource().getName(), r.getUser().getId(), r.getUser().getUsername(), r.getStartTime(), r.getEndTime(), r.getPrice(), r.getStatus());
    }

    public Page<ReservationResponse> search(String username, boolean admin, ReservationStatus status, BigDecimal min, BigDecimal max, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100)
            throw new ApiException(HttpStatus.BAD_REQUEST, "page must be >=0 and size must be 1..100");
        if (min != null && max != null && min.compareTo(max) > 0)
            throw new ApiException(HttpStatus.BAD_REQUEST, "minPrice cannot exceed maxPrice");
        Pageable p = PageRequest.of(page, size, sort == null || sort.isBlank() ? Sort.unsorted() : parseSort(sort));
        Long uid = admin ? null : user(username).getId();
        return rr.search(uid, status, min, max, p).map(this::out);
    }


    public ReservationResponse getById(Long id, String username, boolean admin) {

        Reservation reservation = get(id);

        if (admin) {
            return out(reservation);
        }

        if (!reservation.getUser().getUsername().equals(username)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to access this reservation"
            );
        }

        return out(reservation);
    }

    private Sort parseSort(String s) {
        String[] a = s.split(",");

        String field = a[0];

        Set<String> allowed =
                Set.of("id", "startTime", "endTime", "price", "status");

        if (!allowed.contains(field)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field"
            );
        }

        Sort.Direction direction = Sort.Direction.ASC;

        if (a.length > 1) {
            if (a[1].equalsIgnoreCase("desc")) {
                direction = Sort.Direction.DESC;
            } else if (!a[1].equalsIgnoreCase("asc")) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Sort direction must be asc or desc"
                );
            }
        }

        return Sort.by(direction, field);
    }


    public ReservationResponse createUser(String username, ReservationRequest x) {
        AppUser u = user(username);
        Resource r = resources.findById(x.resourceId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resource not found"));
        times(x.startTime(), x.endTime());
        if (!r.isAvailable()) throw new ApiException(HttpStatus.CONFLICT, "Resource is unavailable");
        if (rr.countOverlapping(r.getId(), x.startTime(), x.endTime()) > 0)
            throw new ApiException(HttpStatus.CONFLICT, "Resource is already booked for the requested period");
        Reservation z = new Reservation();
        z.setUser(u);
        z.setResource(r);
        z.setStartTime(x.startTime());
        z.setEndTime(x.endTime());
        z.setPrice(r.getPrice());
        z.setStatus(ReservationStatus.PENDING);
        return out(rr.save(z));
    }

    public ReservationResponse createAdmin(ReservationAdminRequest x) {
        AppUser u = users.findById(x.userId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Resource r = resources.findById(x.resourceId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resource not found"));
        times(x.startTime(), x.endTime());
        if (rr.countOverlapping(r.getId(), x.startTime(), x.endTime()) > 0)
            throw new ApiException(HttpStatus.CONFLICT, "Resource is already booked for the requested period");
        Reservation z = new Reservation();
        z.setUser(u);
        z.setResource(r);
        z.setStartTime(x.startTime());
        z.setEndTime(x.endTime());
        z.setPrice(x.price());
        z.setStatus(x.status());
        return out(rr.save(z));
    }

public ReservationResponse updateAdmin(Long id, ReservationAdminRequest x) {
    Reservation z = get(id);

    AppUser u = users.findById(x.userId())
            .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "User not found"));

    Resource r = resources.findById(x.resourceId())
            .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Resource not found"));

    times(x.startTime(), x.endTime());

    if (rr.countOverlappingForUpdate(
            id,
            r.getId(),
            x.startTime(),
            x.endTime()) > 0) {

        throw new ApiException(
                HttpStatus.CONFLICT,
                "Resource is already booked for the requested period");
    }

    z.setUser(u);
    z.setResource(r);
    z.setStartTime(x.startTime());
    z.setEndTime(x.endTime());
    z.setPrice(x.price());
    z.setStatus(x.status());

    return out(rr.save(z));
}
    public void deleteAdmin(Long id) {
        rr.delete(get(id));
    }
}
