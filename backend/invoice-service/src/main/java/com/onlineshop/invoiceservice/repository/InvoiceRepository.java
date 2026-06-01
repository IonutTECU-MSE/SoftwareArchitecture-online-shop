package com.onlineshop.invoiceservice.repository;

import com.onlineshop.invoiceservice.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByUserId(Long userId);

    List<Invoice> findByCartId(Long cartId);

    List<Invoice> findByPaymentId(Long paymentId);
}