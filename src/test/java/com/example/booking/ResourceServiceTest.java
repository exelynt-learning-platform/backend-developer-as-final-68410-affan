package com.example.booking;

import com.example.booking.dto.ResourceRequest;
import com.example.booking.entity.Resource;
import com.example.booking.repository.ResourceRepository;
import com.example.booking.service.ResourceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private ResourceService resourceService;

    @Test
    void shouldCreateResource() {

        ResourceRequest request =
                new ResourceRequest(
                        "Meeting Room",
                        "10-person meeting room",
                        new BigDecimal("1500.00"),
                        true
                );

        when(resourceRepository.save(any(Resource.class)))
                .thenAnswer(invocation -> {

                    Resource resource = invocation.getArgument(0);

                    return resource;
                });

        var response = resourceService.create(request);

        assertNotNull(response);
        assertEquals("Meeting Room", response.name());
        assertEquals(
                new BigDecimal("1500.00"),
                response.price()
        );
        assertTrue(response.available());

        verify(resourceRepository).save(any(Resource.class));
    }

    @Test
    void shouldGetResourceById() {

        Resource resource = new Resource();
        resource.setName("Conference Room A");
        resource.setDescription("Meeting room");
        resource.setPrice(new BigDecimal("1500.00"));
        resource.setAvailable(true);

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        var response = resourceService.one(1L);

        assertNotNull(response);
        assertEquals("Conference Room A", response.name());
        assertEquals(
                new BigDecimal("1500.00"),
                response.price()
        );

        verify(resourceRepository).findById(1L);
    }

    @Test
    void shouldUpdateResource() {

        Resource resource = new Resource();
        resource.setName("Old Room");
        resource.setDescription("Old description");
        resource.setPrice(new BigDecimal("1000.00"));
        resource.setAvailable(true);

        ResourceRequest request =
                new ResourceRequest(
                        "Updated Room",
                        "Updated description",
                        new BigDecimal("2000.00"),
                        false
                );

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        when(resourceRepository.save(any(Resource.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response =
                resourceService.update(1L, request);

        assertEquals("Updated Room", response.name());
        assertEquals(
                "Updated description",
                response.description()
        );
        assertEquals(
                new BigDecimal("2000.00"),
                response.price()
        );
        assertFalse(response.available());

        verify(resourceRepository).save(resource);
    }

    @Test
    void shouldDeleteResource() {

        Resource resource = new Resource();

        when(resourceRepository.findById(1L))
                .thenReturn(Optional.of(resource));

        resourceService.delete(1L);

        verify(resourceRepository).delete(resource);
    }

    @Test
    void shouldThrowExceptionWhenResourceDoesNotExist() {

        when(resourceRepository.findById(999L))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(
                        RuntimeException.class,
                        () -> resourceService.one(999L)
                );

        assertEquals(
                "Resource not found",
                exception.getMessage()
        );

        verify(resourceRepository).findById(999L);
    }
}