/*package com.gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gateway.entity.IdempotencyKey;
import com.gateway.repository.IdempotencyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public IdempotencyService(IdempotencyRepository repository) {
        this.repository = repository;
    }

    public Optional<IdempotencyKey> findExisting(String key) {
        return repository.findByKey(key);
    }

    public String hashRequest(Object body) {
        try {
            String json = objectMapper.writeValueAsString(body);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash request body");
        }
    }

    public IdempotencyKey saveNew(String key, String requestHash) {
        IdempotencyKey record = new IdempotencyKey();
        record.setKey(key);
        record.setRequestHash(requestHash);
        record.setStatus("PROCESSING");
        return repository.save(record);
    }

    public void markCompleted(IdempotencyKey record, Object response) {
    try {
        record.setResponseBody(objectMapper.writeValueAsString(response));
        record.setStatus("COMPLETED");
        repository.save(record);
    } catch (Exception e) {
        throw new RuntimeException("Failed to save idempotent response", e);
    }
}

public Object parseResponse(String responseBody) {
    try {
        return objectMapper.readValue(responseBody, Object.class);
    } catch (Exception e) {
        throw new RuntimeException("Failed to parse idempotent response", e);
    }
}

}*/
package com.gateway.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gateway.models.IdempotencyKey;
import com.gateway.repositories.IdempotencyKeyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyKeyRepository repository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyKeyRepository repository) {
        this.repository = repository;
        this.objectMapper = new ObjectMapper();
    }

    // 🔍 Find existing COMPLETED idempotency key
    public Optional<IdempotencyKey> findExisting(String key) {
        return repository.findByKeyAndStatus(key, "COMPLETED");
    }

    // 💾 Save new idempotency record (PROCESSING)
    public IdempotencyKey saveNew(String key, String requestHash) {
        IdempotencyKey record = new IdempotencyKey();
        record.setKey(key);
        record.setRequestHash(requestHash);
        record.setStatus("PROCESSING");
        return repository.save(record);
    }

    // ✅ Mark idempotency record as COMPLETED
    public void markCompleted(IdempotencyKey record, Object response) {
        try {
            record.setResponseBody(objectMapper.writeValueAsString(response));
            record.setStatus("COMPLETED");
            repository.save(record);
        } catch (Exception e) {
            throw new RuntimeException("Failed to store idempotent response", e);
        }
    }

    // 🔁 Convert stored JSON string back to Object
    public Object parseResponse(String responseBody) {
        try {
            return objectMapper.readValue(responseBody, Object.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse stored idempotent response", e);
        }
    }

    // 🔐 Generate SHA-256 hash of request body
    public String hashRequest(Object request) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(
                    objectMapper.writeValueAsString(request)
                            .getBytes(StandardCharsets.UTF_8)
            );
            return bytesToHex(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash request body", e);
        }
    }

    // 🧩 Convert bytes to hex string
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}


