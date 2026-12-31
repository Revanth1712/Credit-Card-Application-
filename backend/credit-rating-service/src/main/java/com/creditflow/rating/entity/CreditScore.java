package com.creditflow.rating.entity;

import com.creditflow.rating.enums.ScoreSource;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String customerId;

    @Column(nullable = false)
    private Integer creditScore;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal annualSalary;

    @Column(nullable = false)
    private Integer existingCardCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScoreSource scoreSource;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}