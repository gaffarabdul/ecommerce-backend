package com.ga.ecommercebe.dto.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEventDto {
    private String eventType; // e.g., PAYMENT_CONFIRMED, PAYMENT_FAILED
    private Long orderId;
    private String paymentTransactionId; // Optional
    private String message; // Optional
}
