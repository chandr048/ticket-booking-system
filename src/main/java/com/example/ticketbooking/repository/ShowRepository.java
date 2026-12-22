package com.example.ticketbooking.repository;

import com.example.ticketbooking.entity.Show;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieIdOrderByStartsAt(Long movieId);
    List<Show> findAllByOrderByStartsAt();
}