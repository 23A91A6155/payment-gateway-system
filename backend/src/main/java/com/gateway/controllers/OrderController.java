package com.gateway.controllers;
import org.springframework.web.server.ResponseStatusException;

import com.gateway.models.Merchant;
import com.gateway.models.Order;
import com.gateway.repositories.OrderRepository;
import com.gateway.services.MerchantService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;



@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final MerchantService merchantService;

    public OrderController(OrderRepository orderRepository,
                           MerchantService merchantService) {
        this.orderRepository = orderRepository;
        this.merchantService = merchantService;
    }

@PostMapping
public ResponseEntity<?> createOrder(
        @RequestHeader("X-Api-Key") String apiKey,
        @RequestHeader("X-Api-Secret") String apiSecret,
        @RequestBody Map<String, Object> body
) {
    Merchant merchant = merchantService.authenticate(apiKey, apiSecret);

    Object amountObj = body.get("amount");
    if (!(amountObj instanceof Number)) {
        return ResponseEntity.badRequest().body(
                Map.of("error", Map.of(
                        "code", "BAD_REQUEST_ERROR",
                        "description", "amount is required"
                ))
        );
    }

    int amount = ((Number) amountObj).intValue();
    if (amount < 100) {
        return ResponseEntity.badRequest().body(
                Map.of("error", Map.of(
                        "code", "BAD_REQUEST_ERROR",
                        "description", "amount must be at least 100"
                ))
        );
    }

    Order order = new Order();
    order.setId("order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
    order.setMerchantId(String.valueOf(merchant.getId()));
    order.setAmount(amount);
    order.setCurrency((String) body.getOrDefault("currency", "INR"));
    order.setReceipt((String) body.get("receipt"));
    order.setNotes(body.get("notes") == null ? null : body.get("notes").toString());
    order.setStatus("created");
    order.setCreatedAt(Instant.now());
    order.setUpdatedAt(Instant.now());

    orderRepository.save(order);

    Map<String, Object> response = new HashMap<>();
    response.put("id", order.getId());
    response.put("merchant_id", order.getMerchantId());
    response.put("amount", order.getAmount());
    response.put("currency", order.getCurrency());
    response.put("receipt", order.getReceipt());
    response.put("notes", body.getOrDefault("notes", Map.of()));
    response.put("status", order.getStatus());
    response.put("created_at", order.getCreatedAt());

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
@GetMapping("/{orderId}")
public ResponseEntity<?> getOrder(
        @RequestHeader("X-Api-Key") String apiKey,
        @RequestHeader("X-Api-Secret") String apiSecret,
        @PathVariable String orderId
) {
    merchantService.authenticate(apiKey, apiSecret);

    return orderRepository.findById(orderId)
            .map(order -> {
                Map<String, Object> response = new HashMap<>();
                response.put("id", order.getId());
                response.put("merchant_id", order.getMerchantId());
                response.put("amount", order.getAmount());
                response.put("currency", order.getCurrency());
                response.put("receipt", order.getReceipt());
                response.put("notes", order.getNotes() == null ? Map.of() : order.getNotes());
                response.put("status", order.getStatus());
                response.put("created_at", order.getCreatedAt());
                response.put("updated_at", order.getUpdatedAt());
                return ResponseEntity.ok(response);
            })
            .orElseGet(() ->
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                            Map.of("error", Map.of(
                                    "code", "NOT_FOUND_ERROR",
                                    "description", "Order not found"
                            ))
                    )
            );
}

// ✅ PUBLIC ORDER DETAILS (NO AUTH)
@GetMapping("/{orderId}/public")
public Order getPublicOrder(@PathVariable String orderId) {

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found"
            ));

    // Return only basic info (safe)
    Order response = new Order();
    response.setId(order.getId());
    response.setAmount(order.getAmount());
    response.setCurrency(order.getCurrency());
    response.setStatus(order.getStatus());

    return response;
}

}