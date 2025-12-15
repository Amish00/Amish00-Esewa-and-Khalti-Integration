package com.academic.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionId; // Unique ID (UUID)
    private String pidx;          // Khalti's Unique ID
    private String gateway;       // "esewa" or "khalti"
    private BigDecimal amount;
    private String status;        // "PENDING", "SUCCESS", "FAILED"
    private String userId;        // Who is paying?

    private LocalDateTime createdAt = LocalDateTime.now();
}
