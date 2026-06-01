package com.onlineshop.invoiceservice.controller;

import com.onlineshop.invoiceservice.dto.InvoiceRequest;
import com.onlineshop.invoiceservice.dto.InvoiceResponse;
import com.onlineshop.invoiceservice.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping
    public InvoiceResponse createInvoice(@Valid @RequestBody InvoiceRequest request) {
        return invoiceService.createInvoice(request);
    }

    @GetMapping("/{id}")
    public InvoiceResponse getInvoiceById(@PathVariable Long id) {
        return invoiceService.getInvoiceById(id);
    }

    @GetMapping("/user/{userId}")
    public List<InvoiceResponse> getInvoicesByUserId(@PathVariable Long userId) {
        return invoiceService.getInvoicesByUserId(userId);
    }

    @GetMapping("/cart/{cartId}")
    public List<InvoiceResponse> getInvoicesByCartId(@PathVariable Long cartId) {
        return invoiceService.getInvoicesByCartId(cartId);
    }

    @GetMapping("/payment/{paymentId}")
    public List<InvoiceResponse> getInvoicesByPaymentId(@PathVariable Long paymentId) {
        return invoiceService.getInvoicesByPaymentId(paymentId);
    }

    @PutMapping("/{id}/cancel")
    public InvoiceResponse cancelInvoice(@PathVariable Long id) {
        return invoiceService.cancelInvoice(id);
    }
}