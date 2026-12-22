package com.example.ticketbooking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ShowResponse(
        Long id,
        String movieTitle,
        String theatreName,
        String screenName,
        Instant startsAt,
        BigDecimal price) {
}