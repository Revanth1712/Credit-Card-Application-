package com.creditcard.application.kafka;

import java.math.BigDecimal;

import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.Customer;

public record ApplicationSubmittedEvent(
        String applicationId,
        String customerId,
        BigDecimal annualSalary,
        int existingCardCount,
        String identityDocumentId) {

    public static ApplicationSubmittedEvent from(Application application) {
        Customer customer = application.getCustomer();
        return new ApplicationSubmittedEvent(
                application.getApplicationId(),
                customer.getCustomerId(),
                customer.getAnnualSalary(),
                customer.getExistingCreditCards(),
                customer.getDocumentNumber());
    }
}