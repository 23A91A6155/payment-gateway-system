/*package com.gateway.controllers;

import com.gateway.models.Payment;
import com.gateway.services.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final PaymentService paymentService;

    public WebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // 🔔 PAYMENT SUCCESS WEBHOOK
    @PostMapping("/payment-success")
    public ResponseEntity<?> paymentSuccessWebhook(
            @RequestBody Map<String, Object> payload
    ) {
        /*
         Example payload:
         {
           "event": "payment.success",
           "payment_id": "pay_xxxxx"
         }
        */

       /* String event = (String) payload.get("event");
        String paymentId = (String) payload.get("payment_id");

        if (!"payment.success".equals(event) || paymentId == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid webhook payload")
            );
        }

        Payment payment = paymentService.markPaymentSuccess(paymentId);

        return ResponseEntity.ok(
                Map.of(
                        "status", "ok",
                        "payment_id", payment.getId(),
                        "payment_status", payment.getStatus()
                )
        );
    }
}*/

package com.gateway.controllers;

import com.gateway.models.Payment;
import com.gateway.models.WebhookLog;
import com.gateway.repositories.WebhookLogRepository;
import com.gateway.services.MerchantService;
import com.gateway.services.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final PaymentService paymentService;
    private final WebhookLogRepository webhookLogRepository;
    private final MerchantService merchantService;

    public WebhookController(
            PaymentService paymentService,
            WebhookLogRepository webhookLogRepository,
            MerchantService merchantService
    ) {
        this.paymentService = paymentService;
        this.webhookLogRepository = webhookLogRepository;
        this.merchantService = merchantService;
    }

    // =====================================================
    // 🔔 EXISTING WEBHOOK (DO NOT TOUCH)
    // =====================================================
    @PostMapping("/payment-success")
    public ResponseEntity<?> paymentSuccessWebhook(
            @RequestBody Map<String, Object> payload
    ) {
        /*
         Example payload:
         {
           "event": "payment.success",
           "payment_id": "pay_xxxxx"
         }
        */

        String event = (String) payload.get("event");
        String paymentId = (String) payload.get("payment_id");

        if (!"payment.success".equals(event) || paymentId == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid webhook payload")
            );
        }

        Payment payment = paymentService.markPaymentSuccess(paymentId);

        return ResponseEntity.ok(
                Map.of(
                        "status", "ok",
                        "payment_id", payment.getId(),
                        "payment_status", payment.getStatus()
                )
        );
    }

    // =====================================================
    // ✅ NEW ENDPOINT 4
    // GET /api/v1/webhooks?limit=10&offset=0
    // =====================================================
    @GetMapping
    public ResponseEntity<?> listWebhooks(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        merchantService.authenticate(apiKey, apiSecret);

        List<WebhookLog> data = webhookLogRepository.findAll();

        return ResponseEntity.ok(
                Map.of(
                        "data", data,
                        "total", data.size(),
                        "limit", limit,
                        "offset", offset
                )
        );
    }

    // =====================================================
    // ✅ NEW ENDPOINT 5
    // POST /api/v1/webhooks/{webhook_id}/retry
    // =====================================================
    @PostMapping("/{webhookId}/retry")
    public ResponseEntity<?> retryWebhook(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret,
            @PathVariable String webhookId
    ) {
        merchantService.authenticate(apiKey, apiSecret);

        WebhookLog log = webhookLogRepository.findById(webhookId)
                .orElseThrow(() -> new RuntimeException("Webhook not found"));

        log.setStatus("pending");
        log.setLastAttemptAt(Instant.now());
        webhookLogRepository.save(log);

        return ResponseEntity.ok(
                Map.of(
                        "id", log.getId(),
                        "status", "pending",
                        "message", "Webhook retry scheduled"
                )
        );
    }
}
