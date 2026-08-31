package com.example.booking.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ResourceRequest(@NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 500) String description,
                              @NotNull @DecimalMin(value = "0.00") BigDecimal price, Boolean available) {
}
