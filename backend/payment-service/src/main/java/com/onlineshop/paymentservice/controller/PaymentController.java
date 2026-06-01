package com.onlineshop.paymentservice.controller;

import com.onlineshop.paymentservice.dto.PaymentRequest;
import com.onlineshop.paymentservice.dto.PaymentResponse;
import com.onlineshop.paymentservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest request) {
        return paymentService.createPayment(request);
    }

    @GetMapping("/{id}")
    public PaymentResponse getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id);
    }

    @GetMapping("/user/{userId}")
    public List<PaymentResponse> getPaymentsByUserId(@PathVariable Long userId) {
        return paymentService.getPaymentsByUserId(userId);
    }

    @GetMapping("/cart/{cartId}")
    public List<PaymentResponse> getPaymentsByCartId(@PathVariable Long cartId) {
        return paymentService.getPaymentsByCartId(cartId);
    }
}