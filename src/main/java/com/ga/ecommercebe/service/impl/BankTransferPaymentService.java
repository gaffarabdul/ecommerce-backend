package com.ga.ecommercebe.service.impl;

import com.ga.ecommercebe.exception.PaymentProcessingException;
import com.ga.ecommercebe.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("bankTransferPaymentService") // Giving it a specific bean name
@Slf4j
public class BankTransferPaymentService implements PaymentService {

    @Override
    public String createPaymentLink(String orderRequest) throws PaymentProcessingException {
        // In a real scenario, orderRequest might be an Order ID or an object with order details
        log.info("Processing bank transfer for order request: {}", orderRequest);

        // Simulate generating instructions for a bank transfer
        String bankDetails = "Bank Name: XYZ Bank\nAccount Number: 1234567890\nIFSC Code: XYZB0001234\nReference: " + orderRequest;
        String instructions = "Please make a payment to the following bank account and quote your order reference. " +
                              "Your order will be processed once payment is confirmed.\n\n" + bankDetails;

        // For a bank transfer, there isn't a "link" in the same way as Stripe.
        // We return the instructions or a confirmation message.
        // This method signature might need to be rethought for true generic payment processing
        // (e.g., returning a PaymentResponse object instead of a String link).
        // For now, we return instructions as a string.
        return instructions;
    }

    @Override
    public String getProviderName() {
        return "bank_transfer";
    }
}
