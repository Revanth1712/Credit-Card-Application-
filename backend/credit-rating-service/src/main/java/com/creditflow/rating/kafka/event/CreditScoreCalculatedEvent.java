package com.creditflow.rating.kafka.event;

import com.creditflow.rating.enums.ScoreSource;

public record CreditScoreCalculatedEvent(

        String applicationId,
        String customerId,
        Integer creditScore,
        ScoreSource scoreSource

) {}