package com.creditflow.card_activation_service.service;

import com.creditflow.card_activation_service.dto.CardApprovalEvent;
import com.creditflow.card_activation_service.dto.CardResponse;
import com.creditflow.card_activation_service.dto.CreditScoreEvent;
import com.creditflow.card_activation_service.entity.CreditCard;
import com.creditflow.card_activation_service.kafka.CardApprovalProducer;
import com.creditflow.card_activation_service.repository.CreditCardRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class CardActivationService {

    private final CreditCardRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final CardApprovalProducer producer;
    private final SecureRandom random = new SecureRandom();

    public CardActivationService(CreditCardRepository repository,
                                 PasswordEncoder passwordEncoder,
                                 CardApprovalProducer producer) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.producer = producer;
    }

    @Transactional
    public void processCreditScoreEvent(CreditScoreEvent event) {
        // Idempotency check: skip if already processed
        if (repository.existsByApplicationId(event.applicationId())) {
            return;
        }

        CreditCard card = new CreditCard();
        card.setApplicationId(event.applicationId());
        card.setCustomerId(event.customerId());
        card.setIdentityDocumentId(event.identityDocumentId());

        switch (event.creditScore()) {
            case 500 -> approveCard(card, "Platinum", new BigDecimal("40000"));
            case 300 -> approveCard(card, "Gold", new BigDecimal("20000"));
            case 150 -> approveCard(card, "Visa", new BigDecimal("10000"));
            default -> {
                card.setStatus("ADDITIONAL_DOCUMENTS_REQUIRED");
                card.setCardType(null);
                card.setCreditLimit(null);
            }
        }

        CreditCard saved = repository.save(card);

        producer.publish(new CardApprovalEvent(
                saved.getApplicationId(),
                saved.getCustomerId(),
                saved.getStatus(),
                saved.getCardType(),
                saved.getCreditLimit(),
                maskCardNumber(saved.getCardNumber()),
                LocalDateTime.now()
        ));
    }

    public CardResponse getCardByApplicationId(String applicationId) {
        CreditCard card = repository.findByApplicationId(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("No card found for applicationId: " + applicationId));
        return toResponse(card);
    }

    public boolean verifyTempPin(String applicationId, String cardNumber, String identityDocumentId, String tempPin) {
        if (applicationId == null || cardNumber == null || identityDocumentId == null || tempPin == null) {
            return false;
        }
        return repository.findByApplicationId(applicationId)
                .filter(card -> cardNumber.equals(card.getCardNumber()))
                .filter(card -> identityDocumentId.equals(card.getIdentityDocumentId()))
                .filter(card -> card.getPinHash() != null)
                .map(card -> passwordEncoder.matches(tempPin, card.getPinHash()))
                .orElse(false);
    }

    private void approveCard(CreditCard card, String cardType, BigDecimal limit) {
        card.setStatus("APPROVED");
        card.setCardType(cardType);
        card.setCreditLimit(limit);
        card.setCardNumber(generateUniqueCardNumber());
        String tempPin = generateTempPin();
        card.setPinHash(passwordEncoder.encode(tempPin));
    }

    private String generateUniqueCardNumber() {
        String candidate;
        do {
            StringBuilder sb = new StringBuilder("4532"); // Demo BIN prefix
            for (int i = 0; i < 12; i++) {
                sb.append(random.nextInt(10));
            }
            candidate = sb.toString();
        } while (repository.existsByCardNumber(candidate));
        return candidate;
    }

    private String generateTempPin() {
        return String.format("%04d", random.nextInt(10000));
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return null;
        return "XXXX-XXXX-XXXX-" + cardNumber.substring(cardNumber.length() - 4);
    }

    private CardResponse toResponse(CreditCard card) {
        return new CardResponse(
                card.getApplicationId(),
                card.getCustomerId(),
                card.getCardNumber(),
                card.getCardType(),
                card.getCreditLimit(),
                card.getStatus(),
                card.getCreatedAt()
        );
    }
}