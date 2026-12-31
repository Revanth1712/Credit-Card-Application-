package com.creditflow.card_activation_service.kafka;

import com.creditflow.card_activation_service.dto.CardApprovalEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CardApprovalProducer {

    private static final String TOPIC = "card-approved";
    private final KafkaTemplate<String, CardApprovalEvent> kafkaTemplate;

    public CardApprovalProducer(KafkaTemplate<String, CardApprovalEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(CardApprovalEvent event) {
        kafkaTemplate.send(TOPIC, event.applicationId(), event);
    }
}