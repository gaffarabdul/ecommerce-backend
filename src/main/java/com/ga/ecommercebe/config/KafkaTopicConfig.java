package com.ga.ecommercebe.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "kafka.topic")
@Data
public class KafkaTopicConfig {
    private String cartEvents;
    private String paymentEvents;
    private String orderCreated;
    private String sendEmail;
}
