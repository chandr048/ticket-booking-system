package com.example.ticketbooking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.ticketbooking.dto.*;
import com.example.ticketbooking.entity.Movie;
import com.example.ticketbooking.entity.User;
import com.example.ticketbooking.repository.MovieRepository;
import com.example.ticketbooking.repository.UserRepository;
import com.example.ticketbooking.service.BookingService;
import com.example.ticketbooking.service.ScreenService;
import com.example.ticketbooking.service.ShowService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
class ConcurrentBookingTest {

    @Autowired MovieRepository movieRepository;
    @Autowired UserRepository userRepository;
    @Autowired ScreenService screenService;
    @Autowired ShowService showService;
    @Autowired BookingService bookingService;

    @Test
    void onlyOneOfManySimultaneousRequestsGetsTheSeat() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Concurrency Test Movie");
        movie.setDurationMin(100);
        movie = movieRepository.save(movie);

        User user = new User();
        user.setName("Tester");
        user.setEmail(UUID.randomUUID() + "@test.com");
        user.setPasswordHash("x");
        user.setRole("USER");
        user = userRepository.save(user);

        var screen = screenService.create(
                new ScreenRequest("Test Theatre", "Test City", "Screen T", 1, 5));
        var show = showService.create(new ShowRequest(
                movie.getId(), screen.getId(),
                Instant.now().plus(1, ChronoUnit.DAYS), new BigDecimal("100")));

        Long seatId = showService.seats(show.id()).get(0).showSeatId();
        Long userId = user.getId();

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    go.await();
                    bookingService.create(userId, new BookingRequest(show.id(), List.of(seatId)));
                    success.incrementAndGet();
                } catch (ResponseStatusException e) {
                    if (e.getStatusCode().value() == 409) {
                        conflict.incrementAndGet();
                    }
                } catch (InterruptedException ignored) {
                }
            });
        }

        ready.await();
        go.countDown(); // release all 20 threads at the same moment
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(1, success.get(), "exactly one booking must win the seat");
        assertEquals(threads - 1, conflict.get(), "all others must get 409");
    }
}