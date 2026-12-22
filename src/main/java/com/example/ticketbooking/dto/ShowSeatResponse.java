package com.example.ticketbooking.dto;

import com.example.ticketbooking.entity.SeatStatus;

public record ShowSeatResponse(
        Long showSeatId,
        String row,
        Integer number,
        SeatStatus status) {
}