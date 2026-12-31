package com.creditflow.card_activation_service.dto;

public record CreditScoreEvent(
        String applicationId,
        String customerId,
        String identityDocumentId,
        int creditScore
) {}