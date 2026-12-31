package com.creditflow.rating.strategy;

import com.creditflow.rating.dto.CreditScoreRequest;

public interface CreditScoreStrategy {

    boolean supports(CreditScoreRequest request);

    int calculate(CreditScoreRequest request);
}