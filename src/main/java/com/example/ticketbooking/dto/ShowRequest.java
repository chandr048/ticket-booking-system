package com.example.ticketbooking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public record ShowRequest(
        @NotNull Long movieId,
        @NotNull Long screenId,
        @NotNull @Future Instant startsAt,
        @NotNull @Positive BigDecimal price) {
}