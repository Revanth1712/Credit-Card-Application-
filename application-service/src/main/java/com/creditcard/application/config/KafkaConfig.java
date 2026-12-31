package com.creditcard.application.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.creditcard.application.kafka.ApplicationEventPublisher;
import com.creditcard.application.kafka.CardApprovalListener;

// Switched off in tests, so they don't need Kafka
@Configuration
@EnableScheduling
@Profile("!test")
public class KafkaConfig {

    @Bean
    public NewTopic applicationSubmittedTopic() {
        return TopicBuilder.name(ApplicationEventPublisher.TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic cardApprovedTopic() {
        return TopicBuilder.name(CardApprovalListener.TOPIC).partitions(3).replicas(1).build();
    }
}