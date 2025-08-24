package com.ga.ecommercebe.dto.order;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequestDto {
    private String deliveryAddress;
    private String paymentMethod;
}
