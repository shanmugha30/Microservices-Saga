package com.booking.models;

import java.math.BigDecimal;

import com.saga.enums.BookingStatus;

public record BookingResponse(Long bookingId, Long userId, Long showId,String seatId, BigDecimal amount, BookingStatus status) {

}
