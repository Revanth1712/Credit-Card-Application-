package com.creditflow.rating.controller;

import com.creditflow.rating.dto.CreditScoreRequest;
import com.creditflow.rating.dto.CreditScoreResponse;
import com.creditflow.rating.service.CreditRatingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CreditRatingController {

    private final CreditRatingService creditRatingService;

    @PostMapping("/internal/credit-scores/calculate")
    public ResponseEntity<CreditScoreResponse> calculateCreditScore(
            @Valid @RequestBody CreditScoreRequest request) {

        return ResponseEntity.ok(
                creditRatingService.calculateCreditScore(request)
        );
    }

    @GetMapping("/credit-scores/{customerId}")
    public ResponseEntity<CreditScoreResponse> getCreditScore(
            @PathVariable String customerId) {

        return ResponseEntity.ok(
                creditRatingService.getCreditScore(customerId)
        );
    }
}