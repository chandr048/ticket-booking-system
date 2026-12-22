package com.example.ticketbooking.controller;

import com.example.ticketbooking.dto.MovieRequest;
import com.example.ticketbooking.entity.Movie;
import com.example.ticketbooking.service.MovieService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService service;

    @GetMapping
    public List<Movie> all() {
        return service.all();
    }

    @PostMapping
    public Movie add(@Valid @RequestBody MovieRequest request) {
        return service.add(request);
    }
}