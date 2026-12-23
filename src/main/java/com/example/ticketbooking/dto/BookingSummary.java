package com.example.ticketbooking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingSummary(
        Long bookingId,
        String movieTitle,
        String theatreName,
        String screenName,
        Instant startsAt,
        List<String> seats,
        BigDecimal total) {
}