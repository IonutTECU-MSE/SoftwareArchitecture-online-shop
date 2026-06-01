package com.onlineshop.invoiceservice.dto;

import com.onlineshop.invoiceservice.model.InvoiceStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class InvoiceResponse {

    private Long invoiceId;
    private String invoiceNumber;
    private Long userId;
    private Long cartId;
    private Long paymentId;
    private String paymentMethod;
    private String paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private InvoiceStatus status;
    private LocalDateTime issuedAt;
}