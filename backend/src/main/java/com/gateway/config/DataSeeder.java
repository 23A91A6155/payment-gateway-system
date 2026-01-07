package com.gateway.config;

import com.gateway.models.Merchant;
import com.gateway.repositories.MerchantRepository;

import jakarta.transaction.Transactional;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder {

    private final MerchantRepository merchantRepository;

    public DataSeeder(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedMerchant() {
        if (merchantRepository.count() == 0) {
            Merchant merchant = new Merchant();
            merchant.setName("Test Merchant");
            merchant.setApiKey("key_test_abc123");
            merchant.setApiSecret("secret_test_xyz789");
            merchant.setActive(true);

            merchantRepository.save(merchant);
        }
    }
}
