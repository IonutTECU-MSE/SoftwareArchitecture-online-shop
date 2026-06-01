package com.onlineshop.paymentservice.processor;

import com.onlineshop.paymentservice.dto.PaymentRequest;
import com.onlineshop.paymentservice.model.Payment;
import com.onlineshop.paymentservice.model.PaymentMethod;
import com.onlineshop.paymentservice.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class InstallmentsPaymentProcessor implements PaymentProcessor {

    @Override
    public boolean supports(PaymentMethod paymentMethod) {
        return PaymentMethod.INSTALLMENTS.equals(paymentMethod);
    }

    @Override
    public Payment process(PaymentRequest request) {
        if (request.getInstallments() == null || request.getInstallments() < 2 || request.getInstallments() > 24) {
            return Payment.builder()
                    .cartId(request.getCartId())
                    .userId(request.getUserId())
                    .amount(request.getAmount())
                    .paymentMethod(PaymentMethod.INSTALLMENTS)
                    .status(PaymentStatus.DECLINED)
                    .message("Installments must be between 2 and 24.")
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        return Payment.builder()
                .cartId(request.getCartId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(PaymentMethod.INSTALLMENTS)
                .status(PaymentStatus.APPROVED)
                .message("Installments payment approved for " + request.getInstallments() + " months.")
                .installments(request.getInstallments())
                .createdAt(LocalDateTime.now())
                .build();
    }
}