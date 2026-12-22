package com.example.ticketbooking.controller;

import com.example.ticketbooking.dto.ScreenRequest;
import com.example.ticketbooking.entity.Screen;
import com.example.ticketbooking.entity.Seat;
import com.example.ticketbooking.service.ScreenService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/screens")
@RequiredArgsConstructor
public class ScreenController {

    private final ScreenService service;

    @PostMapping
    public Screen create(@Valid @RequestBody ScreenRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<Screen> all() {
        return service.all();
    }

    @GetMapping("/{id}/seats")
    public List<Seat> seats(@PathVariable Long id) {
        return service.seatsOf(id);
    }
}