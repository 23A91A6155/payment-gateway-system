package com.gateway.models;

import jakarta.persistence.*;
import java.time.Instant;

import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "orders",
    indexes = {
        @Index(name = "idx_orders_merchant_id", columnList = "merchantId")
    }
)
public class Order {
    // rest of your code stays same


    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "merchant_id", nullable = false)
    private String merchantId;

    private Integer amount;
    private String currency;
    private String receipt;

    @Column(columnDefinition = "text")
    private String notes;


    private String status;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // getters & setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getReceipt() { return receipt; }
    public void setReceipt(String receipt) { this.receipt = receipt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
