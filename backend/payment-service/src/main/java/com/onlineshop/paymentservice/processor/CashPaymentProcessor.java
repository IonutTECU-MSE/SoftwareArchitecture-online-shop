package com.onlineshop.paymentservice.processor;

import com.onlineshop.paymentservice.dto.PaymentRequest;
import com.onlineshop.paymentservice.model.Payment;
import com.onlineshop.paymentservice.model.PaymentMethod;
import com.onlineshop.paymentservice.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CashPaymentProcessor implements PaymentProcessor {

    @Override
    public boolean supports(PaymentMethod paymentMethod) {
        return PaymentMethod.CASH.equals(paymentMethod);
    }

    @Override
    public Payment process(PaymentRequest request) {
        return Payment.builder()
                .cartId(request.getCartId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(PaymentMethod.CASH)
                .status(PaymentStatus.CASH_ON_DELIVERY)
                .message("Payment will be made cash on delivery.")
                .createdAt(LocalDateTime.now())
                .build();
    }
}