package com.creditflow.rating.strategy;

import com.creditflow.rating.dto.CreditScoreRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ExistingCardsStrategyTest {

    private final ExistingCardsStrategy strategy =
            new ExistingCardsStrategy();

    private CreditScoreRequest request(int cards) {
        return new CreditScoreRequest(
                "TEST002",
                new BigDecimal("300000"),
                cards
        );
    }

    @Test
    void shouldSupportTwoCards() {
        assertTrue(strategy.supports(request(2)));
    }

    @Test
    void shouldSupportMoreThanTwoCards() {
        assertTrue(strategy.supports(request(3)));
    }

    @Test
    void shouldNotSupportOneCard() {
        assertFalse(strategy.supports(request(1)));
    }

    @Test
    void shouldNotSupportZeroCards() {
        assertFalse(strategy.supports(request(0)));
    }

    @Test
    void shouldReturn300ForEligibleCustomer() {
        assertEquals(300,
                strategy.calculate(request(2)));
    }
}