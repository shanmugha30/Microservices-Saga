package com.payment.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.saga.event.SeatReservedEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentServiceConsumer {
    private final PaymentInvService paymentInvService;
    private final PaymentServiceProducer paymentProducer;

    public PaymentServiceConsumer(PaymentInvService paymentInvService,PaymentServiceProducer paymentProducer){
        this.paymentInvService=paymentInvService;
        this.paymentProducer= paymentProducer;
    }

    @KafkaListener(topics="seat-reservation-success",groupId = "payment-service-group")
    public void processPaymentForReservedSeats(SeatReservedEvent event){
        log.info("Seat reservation received for payment: bookingId={}, amount={}",
                event.bookingId(), event.amount());
        var result=paymentInvService.processPayment(event.bookingId(), event.amount());
        if (result.success()) {
            log.info("Payment successful: bookingId={}, message={}", event.bookingId(), result.message());
            paymentProducer.PaymentSuccess(event.bookingId(), event.showId(), event.seatId());
        } else {
            log.warn("Payment declined: bookingId={}, message={}", event.bookingId(), result.message());
        }
    }
}
