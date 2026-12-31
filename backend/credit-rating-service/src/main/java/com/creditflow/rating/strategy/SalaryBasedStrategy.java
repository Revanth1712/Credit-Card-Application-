package com.creditflow.rating.strategy;

import com.creditflow.rating.dto.CreditScoreRequest;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;

@Component
@Order(2)
public class SalaryBasedStrategy
        implements CreditScoreStrategy {

    private static final BigDecimal HIGH_SALARY =
            new BigDecimal("200000");

    private static final BigDecimal MEDIUM_SALARY =
            new BigDecimal("50000");

    @Override
    public boolean supports(CreditScoreRequest request) {
        return true;
    }

    @Override
    public int calculate(CreditScoreRequest request) {

        BigDecimal salary = request.annualSalary();

        if (salary.compareTo(HIGH_SALARY) > 0) {
            return 500;
        }

        if (salary.compareTo(MEDIUM_SALARY) >= 0) {
            return 150;
        }

        return 50;
    }
}