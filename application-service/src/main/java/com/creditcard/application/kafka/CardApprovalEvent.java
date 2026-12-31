package com.creditcard.application.kafka;

import java.math.BigDecimal;

public record CardApprovalEvent(
        String applicationId,
        String status,
        String cardType,
        BigDecimal creditLimit,
        Integer creditScore) {
}
