package com.creditflow.card_activation_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CardResponse(
        String applicationId,
        String customerId,
        String cardNumber,
        String cardType,
        BigDecimal creditLimit,
        String status,
        LocalDateTime createdAt
) {}