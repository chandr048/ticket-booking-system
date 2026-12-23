package com.example.ticketbooking.repository;

import com.example.ticketbooking.entity.ShowSeat;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Query("select ss from ShowSeat ss join fetch ss.seat s "
            + "where ss.bookingId in :ids order by s.rowLabel, s.seatNo")
    List<ShowSeat> findByBookingIdInWithSeats(@Param("ids") List<Long> ids);

    @Query("select ss from ShowSeat ss join fetch ss.seat s "
            + "where ss.show.id = :showId order by s.rowLabel, s.seatNo")
    List<ShowSeat> findByShowWithSeats(@Param("showId") Long showId);

    List<ShowSeat> findByBookingId(Long bookingId);

    // Claims seats in ONE atomic statement. Returns how many rows were claimed.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ShowSeat ss set "
            + "ss.status = com.example.ticketbooking.entity.SeatStatus.HELD, "
            + "ss.holdExpiresAt = :expiresAt, "
            + "ss.bookingId = :bookingId, "
            + "ss.version = ss.version + 1 "
            + "where ss.show.id = :showId and ss.id in :ids and ("
            + "ss.status = com.example.ticketbooking.entity.SeatStatus.AVAILABLE "
            + "or (ss.status = com.example.ticketbooking.entity.SeatStatus.HELD "
            + "and ss.holdExpiresAt < :now))")
    int holdSeats(@Param("showId") Long showId,
                  @Param("ids") List<Long> ids,
                  @Param("bookingId") Long bookingId,
                  @Param("expiresAt") Instant expiresAt,
                  @Param("now") Instant now);

    // Turns this booking's unexpired holds into BOOKED
    @Modifying(flushAutomatically = true)
    @Query("update ShowSeat ss set "
            + "ss.status = com.example.ticketbooking.entity.SeatStatus.BOOKED, "
            + "ss.holdExpiresAt = null, "
            + "ss.version = ss.version + 1 "
            + "where ss.bookingId = :bookingId "
            + "and ss.status = com.example.ticketbooking.entity.SeatStatus.HELD "
            + "and ss.holdExpiresAt >= :now")
    int confirmSeats(@Param("bookingId") Long bookingId, @Param("now") Instant now);

    // Frees this booking's held seats (used on cancel)
    @Modifying(flushAutomatically = true)
    @Query("update ShowSeat ss set "
            + "ss.status = com.example.ticketbooking.entity.SeatStatus.AVAILABLE, "
            + "ss.holdExpiresAt = null, ss.bookingId = null, "
            + "ss.version = ss.version + 1 "
            + "where ss.bookingId = :bookingId "
            + "and ss.status = com.example.ticketbooking.entity.SeatStatus.HELD")
    int releaseByBooking(@Param("bookingId") Long bookingId);

    // Frees every hold whose 5 minutes are over
    @Modifying(flushAutomatically = true)
    @Query("update ShowSeat ss set "
            + "ss.status = com.example.ticketbooking.entity.SeatStatus.AVAILABLE, "
            + "ss.holdExpiresAt = null, ss.bookingId = null, "
            + "ss.version = ss.version + 1 "
            + "where ss.status = com.example.ticketbooking.entity.SeatStatus.HELD "
            + "and ss.holdExpiresAt < :now")
    int releaseExpired(@Param("now") Instant now);
}