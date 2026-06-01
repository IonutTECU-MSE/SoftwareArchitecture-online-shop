package com.onlineshop.invoiceservice.service;

import com.onlineshop.invoiceservice.dto.InvoiceRequest;
import com.onlineshop.invoiceservice.dto.InvoiceResponse;
import com.onlineshop.invoiceservice.model.Invoice;
import com.onlineshop.invoiceservice.model.InvoiceStatus;
import com.onlineshop.invoiceservice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceResponse createInvoice(InvoiceRequest request) {
        Invoice invoice = Invoice.builder()
                .userId(request.getUserId())
                .cartId(request.getCartId())
                .paymentId(request.getPaymentId())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(request.getPaymentStatus())
                .subtotal(request.getSubtotal())
                .discountAmount(request.getDiscountAmount())
                .totalAmount(request.getTotalAmount())
                .status(InvoiceStatus.ISSUED)
                .issuedAt(LocalDateTime.now())
                .build();

        Invoice savedInvoice = invoiceRepository.save(invoice);

        savedInvoice.setInvoiceNumber(generateInvoiceNumber(savedInvoice.getId()));

        Invoice finalInvoice = invoiceRepository.save(savedInvoice);

        return mapToResponse(finalInvoice);
    }

    public InvoiceResponse getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));

        return mapToResponse(invoice);
    }

    public List<InvoiceResponse> getInvoicesByUserId(Long userId) {
        return invoiceRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<InvoiceResponse> getInvoicesByCartId(Long cartId) {
        return invoiceRepository.findByCartId(cartId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<InvoiceResponse> getInvoicesByPaymentId(Long paymentId) {
        return invoiceRepository.findByPaymentId(paymentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public InvoiceResponse cancelInvoice(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));

        invoice.setStatus(InvoiceStatus.CANCELLED);

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return mapToResponse(savedInvoice);
    }

    private String generateInvoiceNumber(Long id) {
        return "INV-" + Year.now().getValue() + "-" + String.format("%06d", id);
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        return InvoiceResponse.builder()
                .invoiceId(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .userId(invoice.getUserId())
                .cartId(invoice.getCartId())
                .paymentId(invoice.getPaymentId())
                .paymentMethod(invoice.getPaymentMethod())
                .paymentStatus(invoice.getPaymentStatus())
                .subtotal(invoice.getSubtotal())
                .discountAmount(invoice.getDiscountAmount())
                .totalAmount(invoice.getTotalAmount())
                .status(invoice.getStatus())
                .issuedAt(invoice.getIssuedAt())
                .build();
    }
}