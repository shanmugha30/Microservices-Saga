package com.payment.service;

import java.util.UUID;

import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.saga.event.PaymentEvent;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentServiceProducer {
    private final KafkaTemplate<String,Object> kafkaTemplate;

    public PaymentServiceProducer(KafkaTemplate<String,Object> kafkaTemplate){
        this.kafkaTemplate=kafkaTemplate;
    }

    public void PaymentSuccess(Long bookingId,Long showId,String seatId){
        PaymentEvent event = new PaymentEvent(UUID.randomUUID(), bookingId, seatId, showId);
        try {
            log.info("Publishing payment-success event: bookingId={}", bookingId);
            kafkaTemplate.send("payment-success-event", bookingId.toString(), event)
                    .whenComplete((result, exception) -> {
                        if (exception != null) {
                            log.error("Failed to publish payment-success event: bookingId={}",
                                    bookingId, exception);
                        } else {
                            log.info("Payment-success event published: bookingId={}", bookingId);
                        }
                    });
        } catch (KafkaException exception) {
            log.error("Failed to send payment-success event: bookingId={}", bookingId, exception);
        }
    }

    public void PaymentFailed(Long bookingId,Long showId,String seatId){
        PaymentEvent event = new PaymentEvent(UUID.randomUUID(), bookingId, seatId, showId);
        try {
            log.info("Publishing payment-failed event: bookingId={}", bookingId);
            kafkaTemplate.send("payment-failed-event", bookingId.toString(), event)
                    .whenComplete((result, exception) -> {
                        if (exception != null) {
                            log.error("Failed to publish payment-failed event: bookingId={}",
                                    bookingId, exception);
                        } else {
                            log.info("Payment-failed event published: bookingId={}", bookingId);
                        }
                    });
        } catch (KafkaException exception) {
            log.error("Failed to send payment-failed event: bookingId={}", bookingId, exception);
        }
    }
}
