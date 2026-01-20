/*package com.gateway.repositories;

import com.gateway.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {
}*/

package com.gateway.repositories;
import org.springframework.data.jpa.repository.Query;
import com.gateway.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    boolean existsByOrderId(String orderId);

    List<Payment> findByOrderId(String orderId);
    List<Payment> findByStatus(String status);
    
    long countByStatus(String status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'success'")
    Integer sumSuccessfulAmount();
}

