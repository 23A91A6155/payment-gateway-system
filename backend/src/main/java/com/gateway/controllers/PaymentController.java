/*package com.gateway.controllers;
import org.springframework.web.server.ResponseStatusException;

import com.gateway.models.Order;
import com.gateway.models.Payment;
import com.gateway.repositories.OrderRepository;
import com.gateway.repositories.PaymentRepository;
import com.gateway.services.MerchantService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final MerchantService merchantService;

    public PaymentController(PaymentRepository paymentRepository,
                             OrderRepository orderRepository,
                             MerchantService merchantService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.merchantService = merchantService;
    }
@PostMapping
public ResponseEntity<?> createPayment(
        @RequestHeader("X-Api-Key") String apiKey,
        @RequestHeader("X-Api-Secret") String apiSecret,
        @RequestBody Map<String, Object> body
) {
    merchantService.authenticate(apiKey, apiSecret);

    String orderId = body.get("order_id").toString();
    Integer amount = ((Number) body.get("amount")).intValue();
    String method = body.getOrDefault("method", "card").toString();

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Order not found"
                    )
            );

    Payment payment = new Payment();
    payment.setId("pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
    payment.setOrderId(orderId);
    payment.setAmount(amount);
    payment.setCurrency(order.getCurrency());
    payment.setMethod(method);
    payment.setStatus("success");
    payment.setCreatedAt(Instant.now());
    payment.setUpdatedAt(Instant.now());

    paymentRepository.save(payment);

    return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                    "id", payment.getId(),
                    "order_id", payment.getOrderId(),
                    "amount", payment.getAmount(),
                    "currency", payment.getCurrency(),
                    "method", payment.getMethod(),
                    "status", payment.getStatus(),
                    "created_at", payment.getCreatedAt()
            )
    );
}

}*/

package com.gateway.controllers;

import com.gateway.models.Payment;
import com.gateway.services.MerchantService;
import com.gateway.services.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gateway.repositories.PaymentRepository;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final MerchantService merchantService;
    private final PaymentRepository paymentRepository;//added
    public PaymentController(PaymentService paymentService,
                             MerchantService merchantService,PaymentRepository paymentRepository) {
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
        // 1️⃣ Authenticate merchant
        merchantService.authenticate(apiKey, apiSecret);

        // 2️⃣ Validate request
        String orderId = (String) body.get("order_id");
        String method = (String) body.get("method");

        if (orderId == null || method == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", Map.of(
                            "code", "BAD_REQUEST_ERROR",
                            "description", "order_id and method are required"
                    ))
            );
        }

        // 3️⃣ Create payment (TRANSACTION SAFE)
        Payment payment = paymentService.createPayment(
                orderId,
                (Integer) body.get("amount"),
                (String) body.getOrDefault("currency", "INR"),
                method
        );

        // 4️⃣ Response format (API contract)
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

    // ✅ GET PAYMENT BY ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPaymentById(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret,
            @PathVariable String paymentId
    ) {
        merchantService.authenticate(apiKey, apiSecret);

        Payment payment = paymentService.getPaymentById(paymentId);

        return ResponseEntity.ok(payment);
    }

    // ✅ PUBLIC CREATE PAYMENT (NO AUTH)
@PostMapping("/public")
public ResponseEntity<?> createPublicPayment(@RequestBody Map<String, Object> body) {

    String orderId = (String) body.get("order_id");
    String method = (String) body.get("method");

    if (orderId == null || method == null) {
        return ResponseEntity.badRequest().body(
                Map.of("error", Map.of(
                        "code", "BAD_REQUEST_ERROR",
                        "description", "order_id and method are required"
                ))
        );
    }

    Payment payment = paymentService.createPayment(
            orderId,
            (Integer) body.get("amount"),
            (String) body.getOrDefault("currency", "INR"),
            method
    );

    return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                    "id", payment.getId(),
                    "order_id", payment.getOrderId(),
                    "amount", payment.getAmount(),
                    "currency", payment.getCurrency(),
                    "method", payment.getMethod(),
                    "status", payment.getStatus(),
                    "created_at", payment.getCreatedAt()
            )
    );
}


@PutMapping("/{paymentId}/success")
@ResponseStatus(HttpStatus.OK)
public Payment markPaymentSuccess(
        @PathVariable String paymentId
) {
    return paymentService.markPaymentSuccess(paymentId);
}

@GetMapping
    public ResponseEntity<?> getAllPayments(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret
    ) {
        merchantService.authenticate(apiKey, apiSecret);
        return ResponseEntity.ok(paymentRepository.findAll());
    }

}

