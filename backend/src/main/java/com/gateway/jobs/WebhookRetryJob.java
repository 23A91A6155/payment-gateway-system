package com.gateway.jobs;

import com.gateway.models.WebhookLog;
import com.gateway.repositories.WebhookLogRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class WebhookRetryJob {

    private final WebhookLogRepository webhookLogRepository;

    public WebhookRetryJob(WebhookLogRepository webhookLogRepository) {
        this.webhookLogRepository = webhookLogRepository;
    }

    // Runs every 10 seconds
    @Scheduled(fixedDelay = 10000)
    public void retryFailedWebhooks() {

        List<WebhookLog> failedWebhooks =
                webhookLogRepository.findByStatus("FAILED");

        for (WebhookLog log : failedWebhooks) {
            // simulate retry success
            log.setStatus("SUCCESS");
            log.setLastAttemptAt(Instant.now());
            webhookLogRepository.save(log);
        }
    }
}
