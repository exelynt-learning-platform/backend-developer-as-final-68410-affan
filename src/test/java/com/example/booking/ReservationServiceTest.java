package com.example.booking;

import com.example.booking.dto.ReservationRequest;
import com.example.booking.entity.AppUser;
import com.example.booking.entity.Resource;
import com.example.booking.entity.Role;
import com.example.booking.exception.ApiException;
import com.example.booking.repository.ReservationRepository;
import com.example.booking.repository.ResourceRepository;
import com.example.booking.repository.UserRepository;
import com.example.booking.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    private AppUser user;
    private Resource resource;

    @BeforeEach
    void setUp() {

        user = new AppUser();
        user.setUsername("user");
        user.setPassword("encoded-password");
        user.setRole(Role.USER);

        resource = new Resource();
        resource.setName("Conference Room A");
        resource.setDescription("Meeting room");
        resource.setPrice(new BigDecimal("1500.00"));
        resource.setAvailable(true);
    }

    @Test
    void userShouldCreateReservationSuccessfully() {

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);

        ReservationRequest request =
                new ReservationRequest(
                        1L,
                        start,
                        end
                );

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        when(reservationRepository.countOverlapping(
                null,
                start,
                end
        )).thenReturn(0L);

        when(reservationRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response =
                reservationService.createUser("user", request);

        assertNotNull(response);
        assertEquals("user", response.username());
        assertEquals(new BigDecimal("1500.00"), response.price());
        assertEquals("Conference Room A", response.resourceName());
        assertEquals("PENDING", response.status().name());

        verify(reservationRepository).save(any());
    }

    @Test
    void shouldRejectOverlappingReservation() {

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);

        ReservationRequest request =
                new ReservationRequest(
                        1L,
                        start,
                        end
                );

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        when(reservationRepository.countOverlapping(
                null,
                start,
                end
        )).thenReturn(1L);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> reservationService.createUser("user", request)
        );

        assertEquals(409, exception.getStatus().value());

        assertEquals(
                "Resource is already booked for the requested period",
                exception.getMessage()
        );

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidTimeRange() {

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.minusHours(1);

        ReservationRequest request =
                new ReservationRequest(
                        1L,
                        start,
                        end
                );

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> reservationService.createUser("user", request)
        );

        assertEquals(400, exception.getStatus().value());

        assertEquals(
                "endTime must be after startTime",
                exception.getMessage()
        );

        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnavailableResource() {

        resource.setAvailable(false);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);

        ReservationRequest request =
                new ReservationRequest(
                        1L,
                        start,
                        end
                );

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> reservationService.createUser("user", request)
        );

        assertEquals(409, exception.getStatus().value());

        assertEquals(
                "Resource is unavailable",
                exception.getMessage()
        );

        verify(reservationRepository, never()).save(any());
    }
}