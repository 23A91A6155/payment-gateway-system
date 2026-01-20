package com.gateway.repositories;

import com.gateway.models.WebhookLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WebhookLogRepository extends JpaRepository<WebhookLog, String> {

    List<WebhookLog> findByStatus(String status);
}
