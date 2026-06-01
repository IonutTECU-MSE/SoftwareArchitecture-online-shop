package com.onlineshop.paymentservice.processor;

import com.onlineshop.paymentservice.dto.PaymentRequest;
import com.onlineshop.paymentservice.model.Payment;
import com.onlineshop.paymentservice.model.PaymentMethod;

public interface PaymentProcessor {

    boolean supports(PaymentMethod paymentMethod);

    Payment process(PaymentRequest request);
}