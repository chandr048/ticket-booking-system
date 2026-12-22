package com.example.ticketbooking.repository;

import com.example.ticketbooking.entity.ShowSeat;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Query("select ss from ShowSeat ss join fetch ss.seat s "
            + "where ss.show.id = :showId order by s.rowLabel, s.seatNo")
    List<ShowSeat> findByShowWithSeats(@Param("showId") Long showId);
}