package com.onlineshop.shopfacadeservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {
    private Long userId;
    private String paymentMethod;
    private String cardNumber;
    private String cardHolder;
    private Integer installments;
}