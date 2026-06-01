package com.onlineshop.shopfacadeservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PaymentRequest {
    private Long cartId;
    private Long userId;
    private BigDecimal amount;
    private String paymentMethod;
    private String cardNumber;
    private String cardHolder;
    private Integer installments;
}