package com.example.ticketbooking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BookingRequest(
        @NotNull Long userId,
        @NotNull Long showId,
        @NotEmpty @Size(max = 6) List<Long> showSeatIds) {
}