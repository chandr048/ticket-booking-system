package com.example.ticketbooking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HoldCleanupJob {

    private final BookingService bookingService;

    @Scheduled(fixedDelay = 60_000)
    public void run() {
        bookingService.releaseExpired();
    }
}