package com.creditcard.application.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.Customer;
import com.creditcard.application.entity.DocumentType;
import com.creditcard.application.entity.EmploymentType;
import com.creditcard.application.repository.ApplicationRepository;
import com.creditcard.application.repository.CustomerRepository;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ApplicationEventPublisherTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);

    private ApplicationEventPublisher publisher;

    @BeforeEach
    void saveAnApplication() {
        publisher = new ApplicationEventPublisher(applicationRepository, kafkaTemplate, jsonMapper);
        Customer customer = customerRepository.save(new Customer("Meera Nair", "meera@example.com", "9876543210",
                EmploymentType.SALARIED, new BigDecimal("75000.00"), 1, DocumentType.PASSPORT, "M1234567"));
        applicationRepository.saveAndFlush(new Application("APP-EVENT-1", customer));
    }

    @Test
    void sendsEachApplicationOnce() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        publisher.publishPending();
        publisher.publishPending();

        ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate, times(1)).send(eq("application-submitted"), eq("APP-EVENT-1"), json.capture());
        ApplicationSubmittedEvent event = jsonMapper.readValue(json.getValue(), ApplicationSubmittedEvent.class);
        assertEquals("APP-EVENT-1", event.applicationId());
        assertEquals(1, event.existingCardCount());
        assertEquals("M1234567", event.identityDocumentId());
    }

    @Test
    void triesAgainAfterKafkaWasDown() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("Kafka is down")))
                .thenReturn(CompletableFuture.completedFuture(null));

        publisher.publishPending();
        publisher.publishPending();

        verify(kafkaTemplate, times(2)).send(anyString(), eq("APP-EVENT-1"), anyString());
    }
}