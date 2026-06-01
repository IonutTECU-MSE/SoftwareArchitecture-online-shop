package com.onlineshop.shopfacadeservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CheckoutResponse {
    private CartResponse cart;
    private PaymentResponse payment;
    private InvoiceResponse invoice;
}