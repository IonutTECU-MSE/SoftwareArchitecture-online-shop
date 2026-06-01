package com.onlineshop.invoiceservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InvoiceRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long cartId;

    @NotNull
    private Long paymentId;

    @NotBlank
    private String paymentMethod;

    @NotBlank
    private String paymentStatus;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal subtotal;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal discountAmount;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal totalAmount;
}