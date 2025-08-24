package com.ga.ecommercebe.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = {
    "com.ga.ecommercebe.repository",
    "com.ga.ecommercebe.security.repository"
})
public class JpaConfiguration {
}
