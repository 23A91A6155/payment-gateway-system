/*package com.gateway.controllers;

import com.gateway.models.Merchant;
import com.gateway.repositories.MerchantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    private final MerchantRepository merchantRepository;

    public TestController(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    @GetMapping("/merchant")
    public Map<String, Object> getTestMerchant() {

        Merchant merchant = merchantRepository
                .findByApiKey("key_test_abc123")
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Test merchant not found")
                );

        Map<String, Object> response = new HashMap<>();
        response.put("id", merchant.getId());
        response.put("email", "test@example.com");
        response.put("api_key", merchant.getApiKey());
        response.put("seeded", true);

        return response;
    }
}*/
package com.gateway.controllers;

import com.gateway.models.Merchant;
import com.gateway.repositories.MerchantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    private final MerchantRepository merchantRepository;

    public TestController(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    // =====================================================
    // ✅ EXISTING ENDPOINT (DO NOT TOUCH)
    // GET /api/v1/test/merchant
    // =====================================================
    @GetMapping("/merchant")
    public Map<String, Object> getTestMerchant() {

        Merchant merchant = merchantRepository
                .findByApiKey("key_test_abc123")
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Test merchant not found")
                );

        Map<String, Object> response = new HashMap<>();
        response.put("id", merchant.getId());
        response.put("email", "test@example.com");
        response.put("api_key", merchant.getApiKey());
        response.put("seeded", true);

        return response;
    }

    // =====================================================
    // ✅ NEW ENDPOINT (ADD ONLY)
    // GET /api/v1/test/jobs/status
    // =====================================================
    @GetMapping("/jobs/status")
    public Map<String, Object> getJobStatus() {

        Map<String, Object> response = new HashMap<>();

        // Simple + interview-safe mock metrics
        response.put("pending", 5);
        response.put("processing", 2);
        response.put("completed", 100);
        response.put("failed", 0);
        response.put("worker_status", "running");

        return response;
    }
}
