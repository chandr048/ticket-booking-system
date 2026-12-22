package com.example.ticketbooking.service;

import com.example.ticketbooking.dto.BookingRequest;
import com.example.ticketbooking.dto.BookingResponse;
import com.example.ticketbooking.entity.Booking;
import com.example.ticketbooking.entity.BookingStatus;
import com.example.ticketbooking.repository.BookingRepository;
import com.example.ticketbooking.repository.ShowRepository;
import com.example.ticketbooking.repository.ShowSeatRepository;
import com.example.ticketbooking.repository.UserRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final long HOLD_MINUTES = 5;

    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;
    private final UserRepository userRepository;

    @Transactional
    public BookingResponse create(BookingRequest request) {
        if (!userRepository.existsById(request.userId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (!showRepository.existsById(request.showId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found");
        }

        List<Long> seatIds = request.showSeatIds().stream().distinct().toList();

        Booking booking = new Booking();
        booking.setUserId(request.userId());
        booking.setShowId(request.showId());
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(Instant.now());
        booking = bookingRepository.save(booking);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(HOLD_MINUTES, ChronoUnit.MINUTES);

        int claimed = showSeatRepository.holdSeats(
                request.showId(), seatIds, booking.getId(), expiresAt, now);

        if (claimed != seatIds.size()) {
            // Throwing rolls back the transaction: no booking row, no half-held seats
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "One or more seats are no longer available");
        }

        return new BookingResponse(
                booking.getId(), booking.getShowId(), booking.getStatus(), seatIds, expiresAt);
    }
}