package com.creditflow.rating.kafka.event;

import java.math.BigDecimal;

public record ApplicationSubmittedEvent(

        String applicationId,
        String customerId,
        BigDecimal annualSalary,
        Integer existingCardCount

) {}