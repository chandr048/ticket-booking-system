package com.example.ticketbooking.controller;

import com.example.ticketbooking.dto.ShowRequest;
import com.example.ticketbooking.dto.ShowResponse;
import com.example.ticketbooking.dto.ShowSeatResponse;
import com.example.ticketbooking.service.ShowService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService service;

    @PostMapping
    public ShowResponse create(@Valid @RequestBody ShowRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ShowResponse> list(@RequestParam(required = false) Long movieId) {
        return service.list(movieId);
    }

    @GetMapping("/{id}/seats")
    public List<ShowSeatResponse> seats(@PathVariable Long id) {
        return service.seats(id);
    }
}