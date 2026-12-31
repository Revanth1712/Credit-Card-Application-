package com.creditflow.card_activation_service.controller;

import com.creditflow.card_activation_service.dto.CardResponse;
import com.creditflow.card_activation_service.service.CardActivationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cards")
public class CardActivationController {

    private final CardActivationService cardActivationService;

    public CardActivationController(CardActivationService cardActivationService) {
        this.cardActivationService = cardActivationService;
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<CardResponse> getCardDetails(@PathVariable String applicationId) {
        return ResponseEntity.ok(cardActivationService.getCardByApplicationId(applicationId));
    }

    @PostMapping("/verify-temp-pin")
    public ResponseEntity<Map<String, Object>> verifyTempPin(@RequestBody Map<String, String> payload) {
        String applicationId = payload.get("applicationId");
        String cardNumber = payload.get("cardNumber");
        String identityDocumentId = payload.get("identityDocumentId");
        String tempPin = payload.get("tempPin");

        boolean verified = cardActivationService.verifyTempPin(applicationId, cardNumber, identityDocumentId, tempPin);
        return ResponseEntity.ok(Map.of(
                "applicationId", applicationId != null ? applicationId : "",
                "verified", verified
        ));
    }
}