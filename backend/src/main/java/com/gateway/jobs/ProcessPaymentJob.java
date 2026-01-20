package com.gateway.jobs;

import com.gateway.models.Payment;
import com.gateway.repositories.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Random;

@Component
public class ProcessPaymentJob {

    private final PaymentRepository paymentRepository;
    private final Random random = new Random();

    @Value("${TEST_MODE:false}")
    private boolean testMode;

    @Value("${TEST_PROCESSING_DELAY:1000}")
    private long testProcessingDelay;

    @Value("${TEST_PAYMENT_SUCCESS:true}")
    private boolean testPaymentSuccess;

    public ProcessPaymentJob(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Runs every 5 seconds
    @Scheduled(fixedDelay = 5000)
    public void processPayments() throws InterruptedException {

        List<Payment> payments =
                paymentRepository.findByStatus("processing");

        for (Payment payment : payments) {

            // 1️⃣ Simulate delay
            if (testMode) {
                Thread.sleep(testProcessingDelay);
            } else {
                int delay = 5000 + random.nextInt(5000);
                Thread.sleep(delay);
            }

            // 2️⃣ Decide success / failure
            boolean success;
            if (testMode) {
                success = testPaymentSuccess;
            } else {
                if ("upi".equalsIgnoreCase(payment.getMethod())) {
                    success = random.nextInt(100) < 90;
                } else {
                    success = random.nextInt(100) < 95;
                }
            }

            // 3️⃣ Update payment
            if (success) {
                payment.setStatus("success");
            } else {
                payment.setStatus("failed");
            }

            payment.setUpdatedAt(Instant.now());
            paymentRepository.save(payment);
        }
    }
}
