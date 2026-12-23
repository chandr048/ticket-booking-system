package com.example.ticketbooking.controller;

import com.example.ticketbooking.dto.BookingSummary;
import com.example.ticketbooking.service.MyBookingsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class MyBookingsController {

    private final MyBookingsService service;

    @GetMapping("/mine")
    public List<BookingSummary> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.forUser(Long.valueOf(jwt.getSubject()));
    }
}