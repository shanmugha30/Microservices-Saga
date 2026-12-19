package com.booking.repository;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.saga.event.BookingCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.KafkaException;


@Service
@RequiredArgsConstructor
@Slf4j
public class BookingEventProducer {

    private final KafkaTemplate<String, BookingCreatedEvent> kafkaTemplate;

    public void publish(BookingCreatedEvent event) {
        log.info("Publishing booking-created event: bookingId={}, showId={}, seatId={}",
                event.bookingId(), event.showId(), event.seatId());
        try {
            kafkaTemplate.send("booking-created", event.bookingId().toString(), event)
                    .whenComplete((result, exception) -> {
                        if (exception != null) {
                            log.error("Failed to publish booking-created event: bookingId={}",
                                    event.bookingId(), exception);
                        } else {
                            log.info("Booking-created event published: bookingId={}", event.bookingId());
                        }
                    });
        } catch (KafkaException exception) {
            log.error("Failed to send booking-created event: bookingId={}", event.bookingId(), exception);
        }
    }

}
