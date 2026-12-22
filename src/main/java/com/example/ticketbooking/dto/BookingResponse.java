package com.example.ticketbooking.dto;

import com.example.ticketbooking.entity.BookingStatus;
import java.time.Instant;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        Long showId,
        BookingStatus status,
        List<Long> showSeatIds,
        Instant holdExpiresAt) {
}