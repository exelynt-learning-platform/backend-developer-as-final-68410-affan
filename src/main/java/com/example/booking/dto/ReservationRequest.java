package com.example.booking.dto;


import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull Long resourceId,
        @NotNull @FutureOrPresent LocalDateTime startTime,
        @NotNull LocalDateTime endTime) {
}