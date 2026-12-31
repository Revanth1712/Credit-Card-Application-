package com.creditcard.application.kafka;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.creditcard.application.entity.Application;
import com.creditcard.application.repository.ApplicationRepository;

import tools.jackson.databind.json.JsonMapper;

@Component
public class ApplicationEventPublisher {

    public static final String TOPIC = "application-submitted";

    private static final Logger log = LoggerFactory.getLogger(ApplicationEventPublisher.class);

    private final ApplicationRepository applicationRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public ApplicationEventPublisher(ApplicationRepository applicationRepository,
                                     KafkaTemplate<String, String> kafkaTemplate,
                                     JsonMapper jsonMapper) {
        this.applicationRepository = applicationRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    // Sends anything not sent yet. If Kafka is down, the next run tries again.
    @Scheduled(fixedDelay = 2000)
    public void publishPending() {
        for (Application application : applicationRepository.findTop50BySubmittedEventSentAtIsNullOrderById()) {
            try {
                publish(application);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Could not send {} to Kafka, will retry: {}", application.getApplicationId(), ex.toString());
                return;
            }
        }
    }

    private void publish(Application application) throws Exception {
        String json = jsonMapper.writeValueAsString(ApplicationSubmittedEvent.from(application));
        kafkaTemplate.send(TOPIC, application.getApplicationId(), json).get(10, TimeUnit.SECONDS);
        applicationRepository.markSubmittedEventSent(application.getId(), Instant.now());
        log.info("Sent {} to {}", application.getApplicationId(), TOPIC);
    }
}