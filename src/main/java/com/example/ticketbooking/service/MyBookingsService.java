package com.example.ticketbooking.service;

import com.example.ticketbooking.dto.BookingSummary;
import com.example.ticketbooking.entity.Booking;
import com.example.ticketbooking.entity.BookingStatus;
import com.example.ticketbooking.entity.Show;
import com.example.ticketbooking.entity.ShowSeat;
import com.example.ticketbooking.repository.BookingRepository;
import com.example.ticketbooking.repository.ShowRepository;
import com.example.ticketbooking.repository.ShowSeatRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MyBookingsService {

    private final BookingRepository bookingRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;

    @Transactional(readOnly = true)
    public List<BookingSummary> forUser(Long userId) {
        List<Booking> bookings = bookingRepository
                .findByUserIdAndStatusOrderByCreatedAtDesc(userId, BookingStatus.CONFIRMED);
        if (bookings.isEmpty()) {
            return List.of();
        }

        List<Long> ids = bookings.stream().map(Booking::getId).toList();
        Map<Long, List<String>> seatsByBooking = new HashMap<>();
        for (ShowSeat ss : showSeatRepository.findByBookingIdInWithSeats(ids)) {
            seatsByBooking
                    .computeIfAbsent(ss.getBookingId(), k -> new ArrayList<>())
                    .add(ss.getSeat().getRowLabel() + ss.getSeat().getSeatNo());
        }

        return bookings.stream().map(b -> {
            Show show = showRepository.findById(b.getShowId()).orElseThrow();
            List<String> seats = seatsByBooking.getOrDefault(b.getId(), List.of());
            return new BookingSummary(
                    b.getId(),
                    show.getMovie().getTitle(),
                    show.getScreen().getTheatreName(),
                    show.getScreen().getName(),
                    show.getStartsAt(),
                    seats,
                    show.getPrice().multiply(BigDecimal.valueOf(seats.size())));
        }).toList();
    }
}