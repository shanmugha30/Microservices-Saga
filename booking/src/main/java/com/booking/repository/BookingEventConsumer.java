package com.booking.repository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.booking.service.BookingInventoryService;
import com.saga.enums.BookingStatus;
import com.saga.event.SeatReservationFailedEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BookingEventConsumer {
    private final BookingInventoryService bookingInvService;

    public BookingEventConsumer(BookingInventoryService bookingInvService) {
        this.bookingInvService = bookingInvService;
    }

    @KafkaListener(topics = "seat-reservation-failed", groupId = "booking-service-group")
    public void consumeSeatUnavailableEvent(SeatReservationFailedEvent event) {
        log.warn("Seat reservation failed: bookingId={}, message={}", event.bookingId(), event.message());
        bookingInvService.updateBookingStatus(event.bookingId(),BookingStatus.CANCELLED);
        log.info("Booking cancelled after seat reservation failure: bookingId={}", event.bookingId());
    }

    @KafkaListener(topics = "payment-failed-event", groupId = "booking-service-group")
    public void updateFailedEvents(SeatReservationFailedEvent event) {
        log.warn("Payment failure event received: bookingId={}", event.bookingId());
        bookingInvService.updateBookingStatus(event.bookingId(),BookingStatus.CANCELLED);
        log.info("Booking cancelled after payment failure: bookingId={}", event.bookingId());
    }

    @KafkaListener(topics = "payment-success-event", groupId = "booking-service-group")
    public void updateSuccessEvents(SeatReservationFailedEvent event) {
        log.info("Payment success event received: bookingId={}", event.bookingId());
        bookingInvService.updateBookingStatus(event.bookingId(),BookingStatus.CONFIRMED);
        log.info("Booking confirmed: bookingId={}", event.bookingId());
    }
}
