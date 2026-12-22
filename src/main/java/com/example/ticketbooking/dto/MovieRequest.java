package com.example.ticketbooking.dto;

import jakarta.validation.constraints.*;

public record MovieRequest(
        @NotBlank String title,
        @NotNull @Positive Integer durationMin,
        String language) {
}