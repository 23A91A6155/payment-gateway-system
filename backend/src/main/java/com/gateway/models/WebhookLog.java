package com.gateway.models;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "webhook_logs")
public class WebhookLog {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false)
    private String event;

    @Column(nullable = false)
    private String status; // PENDING, FAILED, SUCCESS

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;

    // getters & setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getLastAttemptAt() { return lastAttemptAt; }
    public void setLastAttemptAt(Instant lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
    }
}
