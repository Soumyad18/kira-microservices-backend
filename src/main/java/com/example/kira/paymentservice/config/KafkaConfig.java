package com.example.kira.paymentservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topic.customer-request}")
    private String customerRequestTopic;

    @Value("${kafka.topic.customer-response}")
    private String customerResponseTopic;

    @Value("${kafka.topic.product-request}")
    private String productRequestTopic;

    @Value("${kafka.topic.product-response}")
    private String productResponseTopic;

    @Value("${kafka.topic.invoice}")
    private String invoiceTopic;

    @Bean
    public NewTopic customerRequestTopic() {
        return TopicBuilder.name(customerRequestTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic customerResponseTopic() {
        return TopicBuilder.name(customerResponseTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic productRequestTopic() {
        return TopicBuilder.name(productRequestTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic productResponseTopic() {
        return TopicBuilder.name(productResponseTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic invoiceTopic() {
        return TopicBuilder.name(invoiceTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
