package com.ga.ecommercebe.service.impl;

import com.ga.ecommercebe.exception.PaymentProcessingException;
import com.ga.ecommercebe.service.PaymentService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service("stripePaymentService") // Giving it a specific bean name
@Slf4j
public class StripePaymentGatewayImpl implements PaymentService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Override
    public String createPaymentLink(String orderRequest) throws PaymentProcessingException {
        log.info("Creating Stripe payment link with order request: {}", orderRequest);
        Stripe.apiKey = stripeApiKey;

        try {
            // For now, let's assume the orderRequest is just the orderId and we use a fixed amount.
            // In a real application, you would parse the orderRequest to get order details.
            long amount = 1000L; // Example amount in cents
            String orderId = orderRequest; // Assuming orderRequest is the order ID or a reference

            PriceCreateParams params =
                    PriceCreateParams.builder()
                            .setCurrency("inr")
                            .setUnitAmount(amount)
                            .setProductData(
                                    PriceCreateParams.ProductData.builder().setName("Order: " + orderId).build()
                            )
                            .build();

            Price price = Price.create(params);
            log.info("Stripe price created: {}", price.getId());

            PaymentLinkCreateParams linkParams =
                    PaymentLinkCreateParams.builder()
                            .addLineItem(
                                    PaymentLinkCreateParams.LineItem.builder()
                                            .setPrice(price.getId())
                                            .setQuantity(1L)
                                            .build()
                            ).setAfterCompletion(
                                    PaymentLinkCreateParams.AfterCompletion.builder()
                                            .setType(PaymentLinkCreateParams.AfterCompletion.Type.REDIRECT)
                                            .setRedirect(
                                                    PaymentLinkCreateParams.AfterCompletion.Redirect.builder()
                                                            .setUrl("https://example.com/payment-success?orderId=" + orderId) // Example success URL
                                                            .build()
                                            )
                                            .build()
                            )
                            .build();

            PaymentLink paymentLink = PaymentLink.create(linkParams);
            log.info("Stripe payment link created: {}", paymentLink.getUrl());
            return paymentLink.getUrl();
        } catch (StripeException e) {
            log.error("Stripe API error while creating payment link for order request {}: {}", orderRequest, e.getMessage());
            throw new PaymentProcessingException("Error processing payment with Stripe: " + e.getMessage(), e);
        }
    }

    @Override
    public String getProviderName() {
        return "stripe";
    }
}
