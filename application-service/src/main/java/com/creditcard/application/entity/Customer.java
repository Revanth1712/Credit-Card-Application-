package com.creditcard.application.entity;

import java.math.BigDecimal;
import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private EmploymentType employmentType;

    private BigDecimal annualSalary;
    private int existingCreditCards;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private DocumentType documentType;

    private String documentNumber;
    private Instant createdAt;
    private Instant updatedAt;

    protected Customer() {
        // required by JPA
    }

    public Customer(String fullName, String email, String phone,
                    EmploymentType employmentType, BigDecimal annualSalary, int existingCreditCards,
                    DocumentType documentType, String documentNumber) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.employmentType = employmentType;
        this.annualSalary = annualSalary;
        this.existingCreditCards = existingCreditCards;
        this.documentType = documentType;
        this.documentNumber = documentNumber;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCustomerId() { return "CUS" + (1000 + id); }    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public BigDecimal getAnnualSalary() { return annualSalary; }
    public int getExistingCreditCards() { return existingCreditCards; }
    public DocumentType getDocumentType() { return documentType; }
    public String getDocumentNumber() { return documentNumber; }
}