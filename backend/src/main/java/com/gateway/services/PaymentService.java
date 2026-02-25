package com.gateway.services;

import com.gateway.models.Order;
import com.gateway.models.Payment;
import com.gateway.repositories.OrderRepository;
import com.gateway.repositories.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // ✅ CREATE PAYMENT (SAFE VERSION)
    @Transactional
    public Payment createPayment(String orderId,
                                 Integer amount,
                                 String currency,
                                 String method,
                                 String vpa,
                                 String cardNumber,
                                 String expiry) {

        // 1️⃣ Check order exists
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"
                ));

        // 2️⃣ Very simple validation (DO NOT BLOCK SAVE)
        if ("upi".equalsIgnoreCase(method)) {
            if (vpa == null || vpa.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "VPA is required for UPI");
            }
        }

        if ("card".equalsIgnoreCase(method)) {
            if (cardNumber == null || cardNumber.isBlank() || expiry == null || expiry.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Card number and expiry required");
            }
        }

        // 3️⃣ Create payment
        Payment payment = new Payment();
        payment.setId("pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        payment.setOrderId(order.getId());
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setMethod(method);
        payment.setStatus("processing");
        payment.setCreatedAt(Instant.now());
        payment.setUpdatedAt(Instant.now());

        // 4️⃣ Save to DB
        Payment saved = paymentRepository.save(payment);

        // 5️⃣ Async processing (success / failed)
        processPaymentAsync(saved.getId());

        return saved;
    }

    // ✅ GET PAYMENT
    public Payment getPaymentById(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"
                ));
    }

    // ✅ MARK PAYMENT SUCCESS
    @Transactional
    public Payment markPaymentSuccess(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"
                ));

        payment.setStatus("success");
        payment.setUpdatedAt(Instant.now());
        return paymentRepository.save(payment);
    }

    // ✅ CAPTURE
    @Transactional
    public Payment capture(String paymentId, Integer amount) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"
                ));

        if (!"processing".equals(payment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment not in capturable state"
            );
        }

        payment.setStatus("success");
        payment.setUpdatedAt(Instant.now());
        return paymentRepository.save(payment);
    }

    // 🔁 ASYNC PROCESSOR
    @Async
    public void processPaymentAsync(String paymentId) {
        try {
            Thread.sleep(3000); // simulate gateway delay

            Payment payment = paymentRepository.findById(paymentId).orElse(null);
            if (payment == null) return;

            boolean success = Math.random() > 0.2; // 80% success

            if (success) {
                payment.setStatus("success");
                payment.setErrorCode(null);
                payment.setErrorDescription(null);
            } else {
                payment.setStatus("failed");
                payment.setErrorCode("PAYMENT_FAILED");
                payment.setErrorDescription("Payment failed by bank");
            }

            payment.setUpdatedAt(Instant.now());
            paymentRepository.save(payment);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}