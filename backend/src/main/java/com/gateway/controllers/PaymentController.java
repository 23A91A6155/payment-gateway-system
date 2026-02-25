package com.gateway.controllers;

import com.gateway.models.Payment;
import com.gateway.services.MerchantService;
import com.gateway.services.PaymentService;
import com.gateway.repositories.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final MerchantService merchantService;
    private final PaymentRepository paymentRepository;

    public PaymentController(
            PaymentService paymentService,
            MerchantService merchantService,
            PaymentRepository paymentRepository
    ) {
        this.paymentService = paymentService;
        this.merchantService = merchantService;
        this.paymentRepository = paymentRepository;
    }

    // ✅ CREATE PAYMENT
    @PostMapping
    public ResponseEntity<?> createPayment(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret,
            @RequestBody Map<String, Object> body
    ) {
        merchantService.authenticate(apiKey, apiSecret);

        String orderId = (String) body.get("order_id");
        String method = (String) body.get("method");
        Integer amount = (Integer) body.get("amount");
        String currency = (String) body.getOrDefault("currency", "INR");

        String vpa = (String) body.get("vpa");
        String cardNumber = (String) body.get("card_number");
        String expiry = (String) body.get("expiry");

        if (orderId == null || method == null || amount == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", Map.of(
                            "code", "BAD_REQUEST_ERROR",
                            "description", "order_id, amount and method are required"
                    ))
            );
        }

        Payment payment = paymentService.createPayment(
                orderId,
                amount,
                currency,
                method,
                vpa,
                cardNumber,
                expiry
        );

        Map<String, Object> response = new HashMap<>();
        response.put("id", payment.getId());
        response.put("order_id", payment.getOrderId());
        response.put("amount", payment.getAmount());
        response.put("currency", payment.getCurrency());
        response.put("method", payment.getMethod());
        response.put("status", payment.getStatus());
        response.put("created_at", payment.getCreatedAt());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ✅ GET PAYMENT
    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPaymentById(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret,
            @PathVariable String paymentId
    ) {
        merchantService.authenticate(apiKey, apiSecret);
        return ResponseEntity.ok(paymentService.getPaymentById(paymentId));
    }

    // ✅ LIST PAYMENTS
    @GetMapping
    public ResponseEntity<?> getAllPayments(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret
    ) {
        merchantService.authenticate(apiKey, apiSecret);
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    // ✅ MARK PAYMENT SUCCESS
    @PutMapping("/{paymentId}/success")
    public ResponseEntity<?> markPaymentSuccess(@PathVariable String paymentId) {
        Payment payment = paymentService.markPaymentSuccess(paymentId);
        return ResponseEntity.ok(payment);
    }

    // ✅ CAPTURE PAYMENT
    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<?> capturePayment(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret,
            @PathVariable String paymentId,
            @RequestBody Map<String, Integer> body
    ) {
        merchantService.authenticate(apiKey, apiSecret);

        Payment payment = paymentService.capture(paymentId, body.get("amount"));
        return ResponseEntity.ok(payment);
    }
}