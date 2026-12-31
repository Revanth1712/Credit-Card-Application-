package com.creditflow.card_activation_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CardApprovalEvent(
        String applicationId,
        String customerId,
        String status,
        String cardType,
        BigDecimal creditLimit,
        String maskedCardNumber,
        LocalDateTime decidedAt
) {}