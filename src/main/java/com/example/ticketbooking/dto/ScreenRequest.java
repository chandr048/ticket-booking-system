package com.example.ticketbooking.dto;

import jakarta.validation.constraints.*;

public record ScreenRequest(
        @NotBlank String theatreName,
        @NotBlank String city,
        @NotBlank String name,
        @NotNull @Min(1) @Max(26) Integer rows,
        @NotNull @Min(1) @Max(30) Integer seatsPerRow) {
}