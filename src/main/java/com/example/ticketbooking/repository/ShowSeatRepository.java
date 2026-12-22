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
            + "where ss.show.id = :showId order by s.rowLabel, s.seatNo")
    List<ShowSeat> findByShowWithSeats(@Param("showId") Long showId);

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
}