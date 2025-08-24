package com.ga.ecommercebe.controller;

import com.ga.ecommercebe.dto.payment.CreatePaymentRequestDto;
import com.ga.ecommercebe.exception.PaymentProcessingException;
import com.ga.ecommercebe.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// For demonstrating multiple providers, typically you'd inject a Map or List
// import java.util.List;
// import java.util.Map;
// import java.util.Optional;

@RestController
@RequestMapping("/api/payment")
@Slf4j
public class PaymentController {

    // Option 1: Inject a specific default provider (e.g., Stripe)
    private final PaymentService defaultPaymentService;

    // Option 2: Inject all providers and select (more advanced)
    // private final Map<String, PaymentService> paymentServices;

    public PaymentController(@Qualifier("stripePaymentService") PaymentService defaultPaymentService) {
                               // Map<String, PaymentService> paymentServices) {
        this.defaultPaymentService = defaultPaymentService;
        // this.paymentServices = paymentServices;
    }

    // This endpoint would ideally take a parameter to specify the payment provider
    // For now, it uses the default (Stripe)
    @PostMapping("/")
    public ResponseEntity<String> createPayment(@RequestBody CreatePaymentRequestDto paymentRequest) {
        log.info("Creating payment for order: {} using method: {}",
                paymentRequest.getOrderId(), paymentRequest.getPaymentMethod());

        // Basic selection logic example (if Map was injected)
        // String providerName = Optional.ofNullable(paymentRequest.getPaymentProvider()).orElse("stripe");
        // PaymentService selectedService = paymentServices.get(providerName + "PaymentService");
        // if (selectedService == null) {
        //     return new ResponseEntity<>("Payment provider not supported: " + providerName, HttpStatus.BAD_REQUEST);
        // }

        PaymentService selectedService = defaultPaymentService; // Using default for now

        try {
            log.info("Using payment provider: {}", selectedService.getProviderName());
            String paymentResponse = selectedService.createPaymentLink(String.valueOf(paymentRequest.getOrderId()));
            log.info("Payment {} response: {}", selectedService.getProviderName(), paymentResponse);
            return new ResponseEntity<>(paymentResponse, HttpStatus.OK);
        } catch (PaymentProcessingException e) {
            log.error("Error creating payment link using provider {}: {}", selectedService.getProviderName(), e.getMessage(), e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
