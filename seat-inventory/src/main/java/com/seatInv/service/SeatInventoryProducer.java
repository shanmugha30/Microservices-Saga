package com.seatInv.service;

import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.saga.event.SeatReservationFailedEvent;
import com.saga.event.SeatReservedEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SeatInventoryProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public SeatInventoryProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishSeatReservedEvent(SeatReservedEvent event) {
        try {
            kafkaTemplate.send("seat-reservation-success", event.bookingId().toString(), event)
                    .whenComplete((result, exception) -> {
                        if (exception != null) {
                            log.error("Failed to publish seat reserved event for payment {}",
                                    event.bookingId(), exception);
                        } else {
                            log.info("Seat reserved event published for payment {}", event.bookingId());
                        }
                    });
        } catch (KafkaException exception) {
            log.error("Failed to send seat reserved event for payment {}", event.bookingId(), exception);
        }
    }

    public void publishSeatUnavailableEvent(SeatReservationFailedEvent event) {
        try {
            kafkaTemplate.send("seat-reservation-failed", event.bookingId().toString(), event)
                    .whenComplete((result, exception) -> {
                        if (exception != null) {
                            log.error("Failed to publish seat unavailable event for booking {}",
                                    event.bookingId(), exception);
                        } else {
                            log.info("Seat unavailable event published for booking {}", event.bookingId());
                        }
                    });
        } catch (KafkaException exception) {
            log.error("Failed to send seat unavailable event for booking {}", event.bookingId(), exception);
        }
    }
}
