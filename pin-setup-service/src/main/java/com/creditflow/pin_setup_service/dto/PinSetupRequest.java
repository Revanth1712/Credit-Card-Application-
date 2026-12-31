package com.creditflow.pin_setup_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PinSetupRequest(
        @NotBlank(message = "applicationId is required")
        String applicationId,

        @NotBlank(message = "cardNumber is required")
        String cardNumber,

        @NotBlank(message = "newPin is required")
        @Pattern(regexp = "^\\d{4}$", message = "PIN must be exactly 4 digits")
        String newPin
) {}