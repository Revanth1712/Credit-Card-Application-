package com.creditcard.application.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.creditcard.application.service.ApplicationService;

import tools.jackson.databind.json.JsonMapper;

@Component
public class CardApprovalListener {

    public static final String TOPIC = "card-approved";

    private static final Logger log = LoggerFactory.getLogger(CardApprovalListener.class);

    private final ApplicationService applicationService;
    private final JsonMapper jsonMapper;

    public CardApprovalListener(ApplicationService applicationService, JsonMapper jsonMapper) {
        this.applicationService = applicationService;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = TOPIC, groupId = "application-service")
    public void onCardApproval(String message) {
        CardApprovalEvent event = jsonMapper.readValue(message, CardApprovalEvent.class);
        applicationService.recordDecision(event);
        log.info("Received {} for {}", event.status(), event.applicationId());
    }
}
