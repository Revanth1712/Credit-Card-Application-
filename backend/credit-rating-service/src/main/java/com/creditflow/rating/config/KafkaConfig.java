package com.creditflow.rating.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String APPLICATION_SUBMITTED =
            "application-submitted";

    public static final String CREDIT_SCORE_CALCULATED =
            "credit-score-calculated";

    public static final String CARD_DECISION_COMPLETED =
            "card-decision-completed";

    @Bean
    public NewTopic applicationSubmittedTopic() {
        return TopicBuilder.name(APPLICATION_SUBMITTED)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic creditScoreCalculatedTopic() {
        return TopicBuilder.name(CREDIT_SCORE_CALCULATED)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic cardDecisionCompletedTopic() {
        return TopicBuilder.name(CARD_DECISION_COMPLETED)
                .partitions(3)
                .replicas(1)
                .build();
    }
}