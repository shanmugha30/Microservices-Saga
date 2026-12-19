package com.seatInv.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.seatInv.models.SeatInventory;

@Repository
public interface SeatInvRepo  extends JpaRepository<SeatInventory, Long> {
    //method to find seat by showId and seatId
    SeatInventory findByShowIdAndSeatId(Long showId, String seatId);
}
