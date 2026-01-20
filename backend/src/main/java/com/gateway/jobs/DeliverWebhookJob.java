package com.gateway.jobs;

import com.gateway.models.Payment;
import com.gateway.repositories.PaymentRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeliverWebhookJob {

    private final PaymentRepository paymentRepository;

    public DeliverWebhookJob(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Runs every 10 seconds
    @Scheduled(fixedDelay = 10000)
    public void deliverPaymentWebhooks() {

        // Find successful payments
        List<Payment> successfulPayments =
                paymentRepository.findAll()
                        .stream()
                        .filter(p -> "success".equals(p.getStatus()))
                        .toList();

        for (Payment payment : successfulPayments) {
            // 🔔 For now just log (next step: real webhook)
            System.out.println(
                "[WEBHOOK] Payment success sent for paymentId=" + payment.getId()
            );
        }
    }
}
