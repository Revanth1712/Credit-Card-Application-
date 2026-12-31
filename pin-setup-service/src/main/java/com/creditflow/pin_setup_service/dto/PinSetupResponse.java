package com.creditflow.pin_setup_service.dto;

import java.time.LocalDateTime;

public record PinSetupResponse(
        String applicationId,
        String maskedCardNumber,
        String status,
        String message,
        LocalDateTime updatedAt
) {}