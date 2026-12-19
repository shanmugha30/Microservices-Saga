package com.seatInv.models;

import com.saga.enums.SeatStatus;

import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "seats")
@Data
public class SeatInventory {
    
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY) 
    private Long Id;
    private String seatId;
    private Long showId;
    private Long bookingId;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    private SeatStatus status;
}
//first thing is to check if seat is available or not for that particular showId