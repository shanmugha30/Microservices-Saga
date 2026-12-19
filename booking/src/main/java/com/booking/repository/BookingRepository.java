package com.booking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.booking.models.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    //create a method to fetch booking by bookingId
    //create a method to fetch booking by userId
    Optional<Booking> findByBookingId(Long bookingId);
    //Optional<Booking> findByUserId(Long userId);
}
