package com.example.booking.dto;

import com.example.booking.entity.ReservationStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record ReservationAdminRequest(@NotNull Long resourceId, @NotNull Long userId,
                                      @NotNull @FutureOrPresent LocalDateTime startTime, @NotNull LocalDateTime endTime,
                                      @NotNull ReservationStatus status,
                                      @NotNull @DecimalMin("0.00") java.math.BigDecimal price) {
}
