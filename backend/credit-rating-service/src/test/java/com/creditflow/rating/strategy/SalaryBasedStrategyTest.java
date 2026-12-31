package com.creditflow.rating.strategy;

import com.creditflow.rating.dto.CreditScoreRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SalaryBasedStrategyTest {

    private final SalaryBasedStrategy strategy =
            new SalaryBasedStrategy();

    private CreditScoreRequest request(String salary) {
        return new CreditScoreRequest(
                "TEST001",
                new BigDecimal(salary),
                0
        );
    }

    @Test
    void shouldReturn500ForHighSalary() {
        assertEquals(500,
                strategy.calculate(request("250000")));
    }

    @Test
    void shouldReturn150ForMediumSalary() {
        assertEquals(150,
                strategy.calculate(request("100000")));
    }

    @Test
    void shouldReturn50ForLowSalary() {
        assertEquals(50,
                strategy.calculate(request("40000")));
    }

    @Test
    void shouldReturn150ForUpperBoundary() {
        assertEquals(150,
                strategy.calculate(request("200000")));
    }

    @Test
    void shouldReturn150ForLowerBoundary() {
        assertEquals(150,
                strategy.calculate(request("50000")));
    }

    @Test
    void shouldReturn500JustAboveUpperBoundary() {
        assertEquals(500,
                strategy.calculate(request("200000.01")));
    }

    @Test
    void shouldReturn50JustBelowLowerBoundary() {
        assertEquals(50,
                strategy.calculate(request("49999.99")));
    }

    @Test
    void shouldReturn50ForZeroSalary() {
        assertEquals(50,
                strategy.calculate(request("0")));
    }
}