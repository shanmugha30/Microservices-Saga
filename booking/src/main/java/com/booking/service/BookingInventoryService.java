package com.booking.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.booking.models.Booking;
import com.booking.models.BookingRequest;
import com.booking.models.BookingResponse;
import com.booking.repository.BookingEventProducer;
import com.booking.repository.BookingRepository;
import com.saga.enums.BookingStatus;
import com.saga.event.BookingCreatedEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BookingInventoryService {

    private final BookingRepository bookingRepository;
    private final BookingEventProducer bookingEventProducer;

    public BookingInventoryService(BookingRepository bookingRepository, BookingEventProducer bookingEventProducer) {
        this.bookingRepository = bookingRepository;
        this.bookingEventProducer = bookingEventProducer;
    }

    public BookingResponse createBooking(BookingRequest request) {

        if (request == null
                || request.userId() == null
                || request.seatId() == null
                || request.amount() == null
                || request.userId() <= 0
                || request.seatId().isEmpty()
                || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid booking request");
        }

        log.info("Creating booking: userId={}, showId={}, seatId={}",
                request.userId(), request.showId(), request.seatId());

        Booking booking = new Booking();

        booking.setUserId(request.userId());
        booking.setSeatId(request.seatId());
        booking.setAmount(request.amount());
        booking.setShowId(request.showId());
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking persisted: bookingId={}, status={}",
                savedBooking.getBookingId(), savedBooking.getStatus());

        BookingCreatedEvent event = 
        new BookingCreatedEvent(UUID.randomUUID(),savedBooking.getBookingId(), savedBooking.getUserId(),
        savedBooking.getShowId(), savedBooking.getSeatId(), savedBooking.getAmount());
        bookingEventProducer.publish(event);

        return toResponse(savedBooking);
    }

    public BookingResponse getBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        return toResponse(booking);
    }

    public BookingResponse updateBookingStatus(Long bookingId,BookingStatus status) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(status);
        Booking updatedBooking = bookingRepository.save(booking);
        log.info("Booking status changed: bookingId={}, oldStatus={}, newStatus={}",
                updatedBooking.getBookingId(), oldStatus, updatedBooking.getStatus());

        return toResponse(updatedBooking);
    }

    private BookingResponse toResponse(Booking booking) {

        return new BookingResponse(booking.getBookingId(), booking.getUserId(), booking.getShowId(), booking.getSeatId(),
                booking.getAmount(), booking.getStatus());
    }

}
