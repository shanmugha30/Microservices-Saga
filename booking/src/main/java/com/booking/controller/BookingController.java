package com.booking.controller;

import org.springframework.web.bind.annotation.RestController;

import com.booking.models.BookingRequest;
import com.booking.models.BookingResponse;
import com.booking.service.BookingInventoryService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.extern.slf4j.Slf4j;



@RestController
@RequestMapping("/api/v1")
@Slf4j
public class BookingController {

    private final BookingInventoryService bookingService;

    public BookingController(BookingInventoryService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/booking")
    public ResponseEntity<BookingResponse> postMethodName(@RequestBody BookingRequest entity) {
        log.info("Booking request received: {}", entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(entity));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getMethodName(@PathVariable Long bookingId) {
        log.info("Booking lookup requested: bookingId={}", bookingId);
        return ResponseEntity.ok(bookingService.getBooking(bookingId));
    }
    
    

}
