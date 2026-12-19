package com.payment.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.payment.models.Payment;
import com.payment.models.PaymentResult;
import com.payment.repository.PaymentRepository;
import com.saga.enums.PaymentStatus;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentInvService {

    private final PaymentRepository repo;
    public PaymentInvService(PaymentRepository repo){
        this.repo=repo;
    }

    public PaymentResult processPayment(Long bookingId, BigDecimal amount) {
        BigDecimal threshold = BigDecimal.valueOf(2000);
        log.info("Processing payment: bookingId={}, amount={}", bookingId, amount);
        if (amount.compareTo(threshold) >= 0) {
            log.warn("Payment declined because amount {} meets or exceeds the limit: bookingId={}",
                    amount, bookingId);
            return new PaymentResult(false, "Insufficeint Funds");
        }
        Payment payment=new Payment();
        payment.setBookingId(bookingId);
        payment.setStatus(PaymentStatus.SUCCESS);
        Payment successPayment=repo.save(payment);
        log.info("Payment recorded: bookingId={}, paymentId={}, status={}",
                bookingId, successPayment.getPaymentId(), successPayment.getStatus());
        return new PaymentResult(true, "success"+successPayment.getPaymentId());
    }

}
