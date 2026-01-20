package com.gateway.jobs;

import com.gateway.repositories.PaymentRepository;
import com.gateway.repositories.RefundRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DashboardMetricsJob {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    public DashboardMetricsJob(
            PaymentRepository paymentRepository,
            RefundRepository refundRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
    }

    // Runs every 10 seconds
    @Scheduled(fixedDelay = 10000)
    public void calculateMetrics() {

        long totalPayments = paymentRepository.count();
        long successPayments = paymentRepository.countByStatus("success");
        long totalRefunds = refundRepository.count();
        Integer totalRevenue = paymentRepository.sumSuccessfulAmount();

        if (totalRevenue == null) {
            totalRevenue = 0;
        }

        System.out.println("📊 DASHBOARD METRICS");
        System.out.println("Total Payments   : " + totalPayments);
        System.out.println("Success Payments : " + successPayments);
        System.out.println("Total Revenue    : ₹" + totalRevenue);
        System.out.println("Total Refunds    : " + totalRefunds);
        System.out.println("-----------------------------");
    }
}
