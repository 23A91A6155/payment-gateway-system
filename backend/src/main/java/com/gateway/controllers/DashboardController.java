package com.gateway.controllers;

import com.gateway.services.MerchantService;
import com.gateway.repositories.PaymentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final PaymentRepository paymentRepository;
    private final MerchantService merchantService;

    public DashboardController(PaymentRepository paymentRepository,
                               MerchantService merchantService) {
        this.paymentRepository = paymentRepository;
        this.merchantService = merchantService;
    }

    /*@GetMapping("/stats")
    public Map<String, Object> getStats(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestHeader("X-Api-Secret") String apiSecret
    ) {
        merchantService.authenticate(apiKey, apiSecret);

        long total = paymentRepository.count();
        long success = paymentRepository.countByStatus("success");
        Integer amount = paymentRepository.sumSuccessfulAmount();

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_transactions", total);
        stats.put("total_amount", amount == null ? 0 : amount);
        stats.put("success_rate", total == 0 ? 0 : (success * 100 / total));

        return stats;
    }*/
   /*@GetMapping("/stats")
public Map<String, Object> getDashboardStats(
        @RequestHeader("X-Api-Key") String apiKey,
        @RequestHeader("X-Api-Secret") String apiSecret
) {
    merchantService.authenticate(apiKey, apiSecret);

    long totalTransactions = paymentRepository.count();
    long successfulPayments = paymentRepository.countByStatus("success");

    Integer totalAmount = paymentRepository.sumSuccessfulAmount();
    if (totalAmount == null) {
        totalAmount = 0;
    }

    int successRate = 0;
    if (totalTransactions > 0) {
        successRate = (int) ((successfulPayments * 100) / totalTransactions);
    }

    Map<String, Object> response = new HashMap<>();
    response.put("total_transactions", totalTransactions);
    response.put("total_amount", totalAmount);
    response.put("success_rate", successRate);

    return response;
}*/

@GetMapping("/stats")
public Map<String, Object> getStats(
        @RequestHeader("X-Api-Key") String apiKey,
        @RequestHeader("X-Api-Secret") String apiSecret
) {
    merchantService.authenticate(apiKey, apiSecret);

    long totalTransactions = paymentRepository.count();
    long successfulTransactions = paymentRepository.countByStatus("success");
    Integer totalAmount = paymentRepository.sumSuccessfulAmount();

    if (totalAmount == null) totalAmount = 0;

    int successRate = totalTransactions == 0
            ? 0
            : (int) ((successfulTransactions * 100) / totalTransactions);

    Map<String, Object> res = new HashMap<>();
    res.put("total_transactions", totalTransactions);
    res.put("total_amount", totalAmount);
    res.put("success_rate", successRate);

    return res;
}


}
