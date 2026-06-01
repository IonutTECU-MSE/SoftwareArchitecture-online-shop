package com.onlineshop.paymentservice.service;

import com.onlineshop.paymentservice.dto.PaymentRequest;
import com.onlineshop.paymentservice.dto.PaymentResponse;
import com.onlineshop.paymentservice.model.Payment;
import com.onlineshop.paymentservice.processor.PaymentProcessor;
import com.onlineshop.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final List<PaymentProcessor> paymentProcessors;

    public PaymentResponse createPayment(PaymentRequest request) {
        PaymentProcessor processor = paymentProcessors.stream()
                .filter(p -> p.supports(request.getPaymentMethod()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Unsupported payment method: " + request.getPaymentMethod()));

        Payment payment = processor.process(request);
        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));

        return mapToResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<PaymentResponse> getPaymentsByCartId(Long cartId) {
        return paymentRepository.findByCartId(cartId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .cartId(payment.getCartId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .message(payment.getMessage())
                .cardLastFour(payment.getCardLastFour())
                .installments(payment.getInstallments())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}