package com.gateway.services;

import com.gateway.models.Refund;
import com.gateway.repositories.RefundRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class RefundWorkerService {

    private final RefundRepository refundRepository;

    public RefundWorkerService(RefundRepository refundRepository) {
        this.refundRepository = refundRepository;
    }

    // Runs every 5 seconds
    @Scheduled(fixedDelay = 5000)
    public void processPendingRefunds() {

        List<Refund> pendingRefunds =
                refundRepository.findByStatus("pending");

        for (Refund refund : pendingRefunds) {
            refund.setStatus("success");
            refund.setProcessedAt(Instant.now());
            refundRepository.save(refund);
        }
    }
}
