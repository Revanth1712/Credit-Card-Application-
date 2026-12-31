package com.creditflow.rating.service;

import com.creditflow.rating.dto.CreditScoreRequest;
import com.creditflow.rating.dto.CreditScoreResponse;
import com.creditflow.rating.entity.CreditScore;
import com.creditflow.rating.enums.ScoreSource;
import com.creditflow.rating.exception.CreditScoreNotFoundException;
import com.creditflow.rating.repository.CreditScoreRepository;
import com.creditflow.rating.strategy.ExistingCardsStrategy;
import com.creditflow.rating.strategy.SalaryBasedStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreditRatingServiceTest {

    private CreditScoreRepository repository;
    private CreditRatingService service;

    @BeforeEach
    void setUp() {
        repository = mock(CreditScoreRepository.class);

        service = new CreditRatingService(
                repository,
                List.of(
                        new ExistingCardsStrategy(),
                        new SalaryBasedStrategy()
                )
        );
    }

    @Test
    void shouldCalculateNewCreditScore() {

        CreditScoreRequest request = new CreditScoreRequest(
                "CUS1001",
                new BigDecimal("250000"),
                1
        );

        when(repository.findByCustomerId("CUS1001"))
                .thenReturn(Optional.empty());

        when(repository.save(any(CreditScore.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreditScoreResponse response =
                service.calculateCreditScore(request);

        assertEquals(500, response.creditScore());
        assertEquals(ScoreSource.CALCULATED, response.scoreSource());

        verify(repository).save(any(CreditScore.class));
    }

    @Test
    void shouldReturnExistingCreditScore() {

        CreditScore existingScore = CreditScore.builder()
                .customerId("CUS1002")
                .creditScore(300)
                .scoreSource(ScoreSource.CALCULATED)
                .build();

        when(repository.findByCustomerId("CUS1002"))
                .thenReturn(Optional.of(existingScore));

        CreditScoreRequest request = new CreditScoreRequest(
                "CUS1002",
                new BigDecimal("350000"),
                0
        );

        CreditScoreResponse response =
                service.calculateCreditScore(request);

        assertEquals(300, response.creditScore());
        assertEquals(ScoreSource.EXISTING, response.scoreSource());

        verify(repository, never()).save(any(CreditScore.class));
    }

    @Test
    void shouldPrioritizeExistingCardsStrategy() {

        CreditScoreRequest request = new CreditScoreRequest(
                "CUS1003",
                new BigDecimal("500000"),
                2
        );

        when(repository.findByCustomerId("CUS1003"))
                .thenReturn(Optional.empty());

        when(repository.save(any(CreditScore.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreditScoreResponse response =
                service.calculateCreditScore(request);

        assertEquals(300, response.creditScore());
        assertEquals(ScoreSource.CALCULATED, response.scoreSource());
    }

    @Test
    void shouldRetrieveStoredCreditScore() {

        CreditScore existingScore = CreditScore.builder()
                .customerId("CUS1004")
                .creditScore(150)
                .scoreSource(ScoreSource.CALCULATED)
                .build();

        when(repository.findByCustomerId("CUS1004"))
                .thenReturn(Optional.of(existingScore));

        CreditScoreResponse response =
                service.getCreditScore("CUS1004");

        assertEquals(150, response.creditScore());
        assertEquals(ScoreSource.EXISTING, response.scoreSource());
    }

    @Test
    void shouldThrowExceptionWhenCreditScoreNotFound() {

        when(repository.findByCustomerId("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(
                CreditScoreNotFoundException.class,
                () -> service.getCreditScore("UNKNOWN")
        );
    }
}