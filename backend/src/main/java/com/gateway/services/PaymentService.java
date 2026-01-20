package com.gateway.services;

import com.gateway.models.Order;
import com.gateway.models.Payment;
import com.gateway.repositories.OrderRepository;
import com.gateway.repositories.PaymentRepository;
import org.springframework.http.HttpStatus;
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

    // 🔥 CREATE PAYMENT
    @Transactional
    public Payment createPayment(String orderId,
                                 Integer amount,
                                 String currency,
                                 String method) {

        // 1️⃣ Check order exists
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        // 2️⃣ Create payment
        Payment payment = new Payment();
        payment.setId("pay_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16));
        payment.setOrderId(order.getId());
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setMethod(method);
        payment.setStatus("processing");
        payment.setCreatedAt(Instant.now());
        payment.setUpdatedAt(Instant.now());

        // 3️⃣ Save
        return paymentRepository.save(payment);
    }

    // ✅ GET PAYMENT BY ID
    public Payment getPaymentById(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));
    }

    // ✅ MARK PAYMENT SUCCESS
    @Transactional
    public Payment markPaymentSuccess(String paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        payment.setStatus("success");
        payment.setUpdatedAt(Instant.now());

        return paymentRepository.save(payment);
    }
    @Transactional
    public Payment capture(String paymentId, Integer amount) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Payment not found"));

    if (!"processing".equals(payment.getStatus())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Payment not in capturable state"
        );
    }

    payment.setStatus("success");
    payment.setUpdatedAt(Instant.now());
    return paymentRepository.save(payment);
}

}

