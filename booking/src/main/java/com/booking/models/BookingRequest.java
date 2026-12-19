package com.booking.models;

import java.math.BigDecimal;

public record BookingRequest( Long userId,Long showId,String seatId,BigDecimal amount) {

}
