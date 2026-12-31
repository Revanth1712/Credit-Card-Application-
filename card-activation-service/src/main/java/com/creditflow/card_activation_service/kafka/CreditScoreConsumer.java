package com.creditflow.card_activation_service.kafka;

import com.creditflow.card_activation_service.dto.CreditScoreEvent;
import com.creditflow.card_activation_service.service.CardActivationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CreditScoreConsumer {

    private final CardActivationService cardActivationService;

    public CreditScoreConsumer(CardActivationService cardActivationService) {
        this.cardActivationService = cardActivationService;
    }

    @KafkaListener(topics = "credit-score-calculated", groupId = "card-activation-group")
    public void consume(CreditScoreEvent event) {
        cardActivationService.processCreditScoreEvent(event);
    }
}