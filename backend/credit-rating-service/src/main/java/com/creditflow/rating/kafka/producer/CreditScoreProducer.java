package com.creditflow.rating.kafka.producer;

import com.creditflow.rating.config.KafkaConfig;
import com.creditflow.rating.kafka.event.CreditScoreCalculatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreditScoreProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishCreditScore(
            CreditScoreCalculatedEvent event) {

        try {

            String message =
                    objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    KafkaConfig.CREDIT_SCORE_CALCULATED,
                    event.applicationId(),
                    message
            ).get(10, TimeUnit.SECONDS);

            log.info("Credit score event published successfully");

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Kafka publishing interrupted", exception);

        } catch (Exception exception) {

            log.error("Failed to publish credit score event");

            throw new IllegalStateException(
                    "Credit score publishing failed", exception);
        }
    }
}