package com.ga.ecommercebe.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "stripe.api")
@Data
public class StripeConfig {
    private String key;
}
