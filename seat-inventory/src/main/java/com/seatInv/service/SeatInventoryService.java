package com.seatInv.service;

import org.springframework.stereotype.Service;

import com.saga.enums.SeatStatus;
import com.seatInv.models.ReservationResult;
import com.seatInv.models.SeatInventory;
import com.seatInv.repository.SeatInvRepo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SeatInventoryService {
    private final SeatInvRepo repo;

    public SeatInventoryService(SeatInvRepo repo) {
        this.repo = repo;
    }

    // first will consume the events from the booking service -booking-created
    public ReservationResult checkSeatAvailability(Long bookingId, Long showId, String seatId) {
        log.info("Checking seat: bookingId={}, showId={}, seatId={}", bookingId, showId, seatId);
        SeatInventory seat = repo.findByShowIdAndSeatId(showId, seatId);
        if (seat.getStatus() == SeatStatus.LOCKED
                && bookingId.equals(seat.getBookingId())) {

            log.info("Seat is already locked for this booking: bookingId={}, showId={}, seatId={}",
                    bookingId, showId, seatId);
            return new ReservationResult(true, null);
        }

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            log.warn("Seat is unavailable: bookingId={}, showId={}, seatId={}, status={}",
                    bookingId, showId, seatId, seat.getStatus());
            return new ReservationResult(
                    false,
                    "Seat already reserved or booked");
        }
        seat.setStatus(SeatStatus.LOCKED);
        seat.setBookingId(bookingId);
        repo.save(seat);
        log.info("Seat locked: bookingId={}, showId={}, seatId={}", bookingId, showId, seatId);
        return new ReservationResult(true, "Seat is Locked"); // Placeholder implementation
    }

    public Boolean updateStaus(Long bookingId, Long showId, String seatId, SeatStatus status) {
        SeatInventory seat = repo.findByShowIdAndSeatId(showId, seatId);
        if (seat.getStatus() == SeatStatus.LOCKED
                && bookingId.equals(seat.getBookingId())) {
                seat.setStatus(status);
                repo.save(seat);
            log.info("Seat status updated: bookingId={}, showId={}, seatId={}, status={}",
                    bookingId, showId, seatId, status);
        } else {
            log.warn("Seat status not updated: bookingId={}, showId={}, seatId={}, currentStatus={}, requestedStatus={}",
                    bookingId, showId, seatId, seat.getStatus(), status);
        }
        return true;
    }
}
