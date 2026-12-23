package com.example.ticketbooking.repository;

import com.example.ticketbooking.entity.Booking;
import com.example.ticketbooking.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, BookingStatus status);

    // Locks the booking row so pay and cancel can't run at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findForUpdate(@Param("id") Long id);

    @Modifying
    @Query("update Booking b set "
            + "b.status = com.example.ticketbooking.entity.BookingStatus.CANCELLED "
            + "where b.status = com.example.ticketbooking.entity.BookingStatus.PENDING "
            + "and b.createdAt < :cutoff")
    int cancelStale(@Param("cutoff") Instant cutoff);
}