package com.onlineshop.paymentservice.processor;

import com.onlineshop.paymentservice.dto.PaymentRequest;
import com.onlineshop.paymentservice.model.Payment;
import com.onlineshop.paymentservice.model.PaymentMethod;
import com.onlineshop.paymentservice.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CardPaymentProcessor implements PaymentProcessor {

    @Override
    public boolean supports(PaymentMethod paymentMethod) {
        return PaymentMethod.CARD.equals(paymentMethod);
    }

    @Override
    public Payment process(PaymentRequest request) {
        if (request.getCardNumber() == null || request.getCardNumber().length() < 12) {
            return buildDeclinedPayment(request, "Invalid card number.");
        }

        String cardLastFour = request.getCardNumber()
                .substring(request.getCardNumber().length() - 4);

        if (request.getCardNumber().endsWith("0000")) {
            return Payment.builder()
                    .cartId(request.getCartId())
                    .userId(request.getUserId())
                    .amount(request.getAmount())
                    .paymentMethod(PaymentMethod.CARD)
                    .status(PaymentStatus.DECLINED)
                    .message("Card payment declined by simulator.")
                    .cardLastFour(cardLastFour)
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        return Payment.builder()
                .cartId(request.getCartId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(PaymentMethod.CARD)
                .status(PaymentStatus.APPROVED)
                .message("Card payment approved.")
                .cardLastFour(cardLastFour)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Payment buildDeclinedPayment(PaymentRequest request, String message) {
        return Payment.builder()
                .cartId(request.getCartId())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .paymentMethod(PaymentMethod.CARD)
                .status(PaymentStatus.DECLINED)
                .message(message)
                .createdAt(LocalDateTime.now())
                .build();
    }
}