package com.ga.ecommercebe.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class OpenAPIConfig {

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI myOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:" + serverPort + contextPath);
        devServer.setDescription("Development server");

        Contact contact = new Contact();
        contact.setEmail("info@scaler.com");
        contact.setName("Scaler E-Commerce");
        contact.setUrl("https://scaler.com");

        License license = new License()
                .name("Apache 2.0")
                .url("http://www.apache.org/licenses/LICENSE-2.0");

        Info info = new Info()
                .title("Scaler E-Commerce API")
                .version("1.0.0")
                .contact(contact)
                .description("This API exposes endpoints for the Scaler E-Commerce application. " +
                        "Use the 'Authorize' button to add your token (obtained from /users/login) for authenticated endpoints.")
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(Arrays.asList(devServer))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("Custom")
                                        .description("Custom token obtained from /users/login endpoint")
                        ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
