package com.example.ticketbooking.service;

import com.example.ticketbooking.dto.BookingRequest;
import com.example.ticketbooking.dto.BookingResponse;
import com.example.ticketbooking.entity.Booking;
import com.example.ticketbooking.entity.BookingStatus;
import com.example.ticketbooking.entity.ShowSeat;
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
    public BookingResponse create(Long userId, BookingRequest request) {
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (!showRepository.existsById(request.showId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Show not found");
        }

        List<Long> seatIds = request.showSeatIds().stream().distinct().toList();

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setShowId(request.showId());
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(Instant.now());
        booking.setSeatCount(seatIds.size());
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

    // Mock payment: always succeeds, as long as the hold is still valid
    @Transactional
    public BookingResponse pay(Long userId, Long bookingId) {
        Booking booking = findOwned(userId, bookingId);

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return toResponse(booking); // paying twice is harmless
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking was cancelled or expired");
        }

        int confirmed = showSeatRepository.confirmSeats(bookingId, Instant.now());
        if (confirmed != booking.getSeatCount()) {
            // Hold expired (or a seat was taken by someone else). Roll back.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seat hold expired, please book again");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse cancel(Long userId, Long bookingId) {
        Booking booking = findOwned(userId, bookingId);

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Confirmed bookings can't be cancelled yet");
        }
        showSeatRepository.releaseByBooking(bookingId);
        booking.setStatus(BookingStatus.CANCELLED);
        return toResponse(booking);
    }

    // Called by the scheduler every minute
    @Transactional
    public void releaseExpired() {
        Instant now = Instant.now();
        bookingRepository.cancelStale(now.minus(HOLD_MINUTES, ChronoUnit.MINUTES));
        showSeatRepository.releaseExpired(now);
    }

    // Someone else's booking looks exactly like a missing one (404)
    private Booking findOwned(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findForUpdate(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!booking.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        return booking;
    }

    private BookingResponse toResponse(Booking booking) {
        List<ShowSeat> seats = showSeatRepository.findByBookingId(booking.getId());
        Instant expiresAt = seats.stream()
                .map(ShowSeat::getHoldExpiresAt)
                .filter(t -> t != null)
                .findFirst().orElse(null);
        return new BookingResponse(
                booking.getId(), booking.getShowId(), booking.getStatus(),
                seats.stream().map(ShowSeat::getId).toList(), expiresAt);
    }
}