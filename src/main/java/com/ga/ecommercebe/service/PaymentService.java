package com.ga.ecommercebe.service;

import com.ga.ecommercebe.exception.PaymentProcessingException;

public interface PaymentService {
    String createPaymentLink(String orderRequest) throws PaymentProcessingException;
    String getProviderName();
}
