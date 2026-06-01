package com.onlineshop.paymentservice.dto;

import com.onlineshop.paymentservice.model.PaymentMethod;
import com.onlineshop.paymentservice.model.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class PaymentResponse {

    private Long paymentId;
    private Long cartId;
    private Long userId;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String message;
    private String cardLastFour;
    private Integer installments;
    private LocalDateTime createdAt;
}