package com.onlineshop.shopfacadeservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PaymentResponse {
    private Long paymentId;
    private Long cartId;
    private Long userId;
    private BigDecimal amount;
    private String paymentMethod;
    private String status;
    private String message;
    private String cardLastFour;
    private Integer installments;
    private LocalDateTime createdAt;
}