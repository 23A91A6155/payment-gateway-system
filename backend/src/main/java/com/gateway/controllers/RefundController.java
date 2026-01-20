package com.gateway.controllers;

import com.gateway.models.Refund;
import com.gateway.repositories.RefundRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/refunds")
public class RefundController {

    private final RefundRepository refundRepository;

    public RefundController(RefundRepository refundRepository) {
        this.refundRepository = refundRepository;
    }

    @PostMapping
    public ResponseEntity<?> createRefund(@RequestBody Map<String, Object> body) {

        String paymentId = (String) body.get("payment_id");
        Integer amount = (Integer) body.get("amount");

        Refund refund = new Refund();
        refund.setId("rfnd_" + UUID.randomUUID().toString().substring(0, 16));
        refund.setPaymentId(paymentId);
        refund.setAmount(amount);
        refund.setStatus("pending");
        refund.setCreatedAt(Instant.now());
        refund.setUpdatedAt(Instant.now());

        refundRepository.save(refund);

        return ResponseEntity.status(HttpStatus.CREATED).body(refund);
    }
}
