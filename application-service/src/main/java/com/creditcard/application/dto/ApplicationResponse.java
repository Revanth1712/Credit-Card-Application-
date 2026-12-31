package com.creditcard.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.ApplicationStatus;
import com.creditcard.application.entity.CardType;

public record ApplicationResponse(
        String applicationId,
        String customerId,
        ApplicationStatus status,
        Integer creditScore,
        CardType cardType,
        BigDecimal creditLimit,
        Instant submittedAt,
        Instant updatedAt) {

    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(
                application.getApplicationId(),
                application.getCustomer().getCustomerId(),
                application.getStatus(),
                application.getCreditScore(),
                application.getCardType(),
                application.getCreditLimit(),
                application.getSubmittedAt(),
                application.getUpdatedAt());
    }
}