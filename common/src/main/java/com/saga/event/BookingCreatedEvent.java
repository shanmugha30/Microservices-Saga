package com.saga.event;

import java.math.BigDecimal;
import java.util.UUID;

public record BookingCreatedEvent(UUID eventId,Long bookingId, Long userId,Long showId,String seatId,BigDecimal amount) {

}
