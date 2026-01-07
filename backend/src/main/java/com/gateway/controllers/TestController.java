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
}
