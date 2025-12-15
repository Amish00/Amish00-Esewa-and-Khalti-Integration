package com.academic.payment.repository;

import com.academic.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByPidx(String pidx);
    Optional<Payment> findByTransactionId(String transactionId);
}