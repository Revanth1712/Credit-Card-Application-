package com.creditflow.rating.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreditScoreRequest(

    @NotBlank(message = "Customer ID is required")
    @Size(max = 100)
    String customerId,

    @NotNull(message = "Annual salary is required")
    @DecimalMin(value = "0.00",
            message = "Salary cannot be negative")
    @Digits(integer = 13, fraction = 2)
    BigDecimal annualSalary,

    @NotNull(message = "Existing card count is required")
    @Min(value = 0,
            message = "Card count cannot be negative")
    Integer existingCardCount

) {}