package com.creditflow.rating.kafka.consumer;

import com.creditflow.rating.config.KafkaConfig;
import com.creditflow.rating.dto.CreditScoreRequest;
import com.creditflow.rating.dto.CreditScoreResponse;
import com.creditflow.rating.kafka.event.ApplicationSubmittedEvent;
import com.creditflow.rating.kafka.event.CreditScoreCalculatedEvent;
import com.creditflow.rating.kafka.producer.CreditScoreProducer;
import com.creditflow.rating.service.CreditRatingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationConsumer {

    private final CreditRatingService creditRatingService;
    private final CreditScoreProducer creditScoreProducer;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = KafkaConfig.APPLICATION_SUBMITTED,
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeApplication(String message) {

        log.info("Application event received");

        ApplicationSubmittedEvent event =
                objectMapper.readValue(
                        message,
                        ApplicationSubmittedEvent.class
                );

        if (event.applicationId() == null ||
                event.applicationId().isBlank()) {

            throw new IllegalArgumentException(
                    "Application ID is required");
        }

        CreditScoreRequest request =
                new CreditScoreRequest(
                        event.customerId(),
                        event.annualSalary(),
                        event.existingCardCount()
                );

        CreditScoreResponse response =
                creditRatingService.calculateCreditScore(request);

        CreditScoreCalculatedEvent calculatedEvent =
                new CreditScoreCalculatedEvent(
                        event.applicationId(),
                        response.customerId(),
                        response.creditScore(),
                        response.scoreSource()
                );

        creditScoreProducer.publishCreditScore(calculatedEvent);

        log.info("Application event processed successfully");
    }
}