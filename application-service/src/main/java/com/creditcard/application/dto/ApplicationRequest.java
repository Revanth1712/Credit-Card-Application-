package com.creditcard.application.dto;

import java.math.BigDecimal;
import java.util.Locale;

import com.creditcard.application.entity.DocumentType;
import com.creditcard.application.entity.EmploymentType;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ApplicationRequest(

        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 100, message = "Full name must be 3 to 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 255, message = "Email is too long")
        String email,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "\\+?[0-9]{10,15}", message = "Enter a valid phone number")
        String phone,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @NotNull(message = "Annual salary is required")
        @Positive(message = "Annual salary must be greater than zero")
        @Digits(integer = 13, fraction = 2, message = "Annual salary is not a valid amount")
        BigDecimal annualSalary,

        @NotNull(message = "Existing credit card count is required")
        @PositiveOrZero(message = "Credit card count cannot be negative")
        Integer existingCreditCards,

        @NotNull(message = "Identity document type is required")
        DocumentType documentType,

        @NotBlank(message = "Identity document number is required")
        @Pattern(regexp = "[A-Z0-9-]{4,30}", message = "Document number must be 4 to 30 letters, digits or hyphens")
        String documentNumber) {

    public ApplicationRequest {
        fullName = trim(fullName);
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
        phone = trim(phone);
        documentNumber = documentNumber == null ? null : documentNumber.trim().toUpperCase(Locale.ROOT);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}