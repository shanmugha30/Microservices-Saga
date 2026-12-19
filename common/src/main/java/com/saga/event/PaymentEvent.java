package com.saga.event;

import java.util.UUID;

public record PaymentEvent(UUID eventId,Long bookingId,String seatId,Long showId) {

}
