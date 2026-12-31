package com.creditflow.rating.strategy;

import com.creditflow.rating.dto.CreditScoreRequest;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Component
@Order(1)
public class ExistingCardsStrategy
        implements CreditScoreStrategy {

    @Override
    public boolean supports(CreditScoreRequest request) {
        return request.existingCardCount() >= 2;
    }

    @Override
    public int calculate(CreditScoreRequest request) {
        return 300;
    }
}