package com.example.ticketbooking.service;

import com.example.ticketbooking.dto.MovieRequest;
import com.example.ticketbooking.entity.Movie;
import com.example.ticketbooking.repository.MovieRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository repository;

    public List<Movie> all() {
        return repository.findAll();
    }

    public Movie add(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.title());
        movie.setDurationMin(request.durationMin());
        movie.setLanguage(request.language());
        return repository.save(movie);
    }
}