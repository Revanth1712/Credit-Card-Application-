package com.creditcard.application.entity;

import java.math.BigDecimal;
import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@DynamicUpdate
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String applicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private ApplicationStatus status;

    private Integer creditScore;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private CardType cardType;

    private BigDecimal creditLimit;
    private Instant submittedAt;
    private Instant updatedAt;
    private Instant submittedEventSentAt;

    protected Application() {
        // required by JPA
    }

    public Application(String applicationId, Customer customer) {
        this.applicationId = applicationId;
        this.customer = customer;
        this.status = ApplicationStatus.PENDING;
    }
    public void recordDecision(ApplicationStatus decision, Integer creditScore,
                               CardType cardType, BigDecimal creditLimit) {
        this.status = decision;
        this.creditScore = creditScore;
        this.cardType = cardType;
        this.creditLimit = creditLimit;
    }
    @PrePersist
    void onCreate() {
        submittedAt = Instant.now();
        updatedAt = submittedAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getApplicationId() { return applicationId; }
    public Customer getCustomer() { return customer; }
    public ApplicationStatus getStatus() { return status; }
    public Integer getCreditScore() { return creditScore; }
    public CardType getCardType() { return cardType; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}