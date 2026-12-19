package com.saga.event;

import java.math.BigDecimal;
import java.util.UUID;

public record SeatReservedEvent(UUID eventId,Long bookingId, Long showId,Long userId, String seatId,BigDecimal amount) {

}
