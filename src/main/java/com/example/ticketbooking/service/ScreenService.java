package com.example.ticketbooking.service;

import com.example.ticketbooking.dto.ScreenRequest;
import com.example.ticketbooking.entity.Screen;
import com.example.ticketbooking.entity.Seat;
import com.example.ticketbooking.repository.ScreenRepository;
import com.example.ticketbooking.repository.SeatRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    @Transactional
    public Screen create(ScreenRequest request) {
        Screen screen = new Screen();
        screen.setTheatreName(request.theatreName());
        screen.setCity(request.city());
        screen.setName(request.name());
        screen = screenRepository.save(screen);

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < request.rows(); r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            for (int n = 1; n <= request.seatsPerRow(); n++) {
                Seat seat = new Seat();
                seat.setScreen(screen);
                seat.setRowLabel(rowLabel);
                seat.setSeatNo(n);
                seats.add(seat);
            }
        }
        seatRepository.saveAll(seats);
        return screen;
    }

    public List<Screen> all() {
        return screenRepository.findAll();
    }

    public List<Seat> seatsOf(Long screenId) {
        if (!screenRepository.existsById(screenId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Screen not found");
        }
        return seatRepository.findByScreenIdOrderByRowLabelAscSeatNoAsc(screenId);
    }
}