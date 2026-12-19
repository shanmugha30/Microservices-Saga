package com.saga.event;

import java.util.UUID;

public record SeatReservationFailedEvent(UUID eventId,Long bookingId, Long userId,String message) {


}
