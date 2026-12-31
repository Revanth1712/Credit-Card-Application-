package com.creditflow.rating.service;

import com.creditflow.rating.dto.CreditScoreRequest;
import com.creditflow.rating.dto.CreditScoreResponse;
import com.creditflow.rating.entity.CreditScore;
import com.creditflow.rating.enums.ScoreSource;
import com.creditflow.rating.exception.CreditScoreNotFoundException;
import com.creditflow.rating.repository.CreditScoreRepository;
import com.creditflow.rating.strategy.CreditScoreStrategy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class CreditRatingService {

    private final CreditScoreRepository repository;

    private final List<CreditScoreStrategy> strategies;

    @Transactional
    public CreditScoreResponse calculateCreditScore(
            @Valid @NotNull CreditScoreRequest request) {

        log.info("Credit score calculation requested");

        Optional<CreditScore> existingScore =
                repository.findByCustomerId(
                        request.customerId());

        if (existingScore.isPresent()) {

            log.info("Existing credit score retrieved");

            return mapToResponse(
                    existingScore.get(),
                    ScoreSource.EXISTING
            );
        }

        int score = strategies.stream()
                .filter(strategy ->
                        strategy.supports(request))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No suitable strategy found"))
                .calculate(request);

        CreditScore creditScore = CreditScore.builder()
                .customerId(request.customerId())
                .annualSalary(request.annualSalary())
                .existingCardCount(
                        request.existingCardCount())
                .creditScore(score)
                .scoreSource(ScoreSource.CALCULATED)
                .build();

        CreditScore savedScore =
                repository.save(creditScore);

        log.info("New credit score calculated and saved");

        return mapToResponse(
                savedScore,
                ScoreSource.CALCULATED
        );
    }

    @Transactional(readOnly = true)
    public CreditScoreResponse getCreditScore(
            String customerId) {

        CreditScore creditScore =
                repository.findByCustomerId(customerId)
                        .orElseThrow(() ->
                            new CreditScoreNotFoundException(
                                "Credit score not found"));

        return mapToResponse(
                creditScore,
                ScoreSource.EXISTING
        );
    }

    private CreditScoreResponse mapToResponse(
            CreditScore creditScore,
            ScoreSource source) {

        return new CreditScoreResponse(
                creditScore.getCustomerId(),
                creditScore.getCreditScore(),
                source,
                creditScore.getUpdatedAt()
        );
    }
}