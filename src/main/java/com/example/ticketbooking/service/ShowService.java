package com.example.ticketbooking.service;

import com.example.ticketbooking.dto.ShowRequest;
import com.example.ticketbooking.dto.ShowResponse;
import com.example.ticketbooking.dto.ShowSeatResponse;
import com.example.ticketbooking.entity.*;
import com.example.ticketbooking.repository.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public ShowResponse create(ShowRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> notFound("Movie not found"));
        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() -> notFound("Screen not found"));

        Show show = new Show();
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartsAt(request.startsAt());
        show.setPrice(request.price());
        show = showRepository.save(show);

        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seatRepository.findByScreenIdOrderByRowLabelAscSeatNoAsc(screen.getId())) {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(show);
            showSeat.setSeat(seat);
            showSeats.add(showSeat);
        }
        showSeatRepository.saveAll(showSeats);
        return toResponse(show);
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> list(Long movieId) {
        List<Show> shows = (movieId == null)
                ? showRepository.findAllByOrderByStartsAt()
                : showRepository.findByMovieIdOrderByStartsAt(movieId);
        return shows.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ShowSeatResponse> seats(Long showId) {
        if (!showRepository.existsById(showId)) {
            throw notFound("Show not found");
        }
        Instant now = Instant.now();
        return showSeatRepository.findByShowWithSeats(showId).stream()
                .map(ss -> {
                    SeatStatus status = ss.getStatus();
                    if (status == SeatStatus.HELD && ss.getHoldExpiresAt() != null
                            && ss.getHoldExpiresAt().isBefore(now)) {
                        status = SeatStatus.AVAILABLE;
                    }
                    return new ShowSeatResponse(
                            ss.getId(),
                            ss.getSeat().getRowLabel(),
                            ss.getSeat().getSeatNo(),
                            status);
                })
                .toList();
    }

    private ShowResponse toResponse(Show show) {
        return new ShowResponse(
                show.getId(),
                show.getMovie().getTitle(),
                show.getScreen().getTheatreName(),
                show.getScreen().getName(),
                show.getStartsAt(),
                show.getPrice());
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}