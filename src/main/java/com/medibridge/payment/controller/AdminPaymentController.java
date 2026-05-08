package com.medibridge.payment.controller;

import com.medibridge.payment.dto.RefundRequest;
import com.medibridge.payment.dto.InvoiceDTO;
import com.medibridge.payment.dto.PaymentTransactionDTO;
import com.medibridge.payment.service.PaymentService;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Payment Management APIs
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/payments")
public class AdminPaymentController {

    private final PaymentService paymentService;

    public AdminPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Get all invoices (admin)
     */
    @GetMapping("/invoices")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<InvoiceDTO>> getAllInvoices(Pageable pageable) {
        log.info("GET /api/v1/admin/payments/invoices - Fetching all invoices");
        Page<InvoiceDTO> invoices = paymentService.getAllInvoices(pageable);
        return ResponseEntity.ok(invoices);
    }

    /**
     * Get all transactions (admin)
     */
    @GetMapping("/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<PaymentTransactionDTO>> getAllTransactions(Pageable pageable) {
        log.info("GET /api/v1/admin/payments/transactions - Fetching all transactions");
        Page<PaymentTransactionDTO> transactions = paymentService.getAllTransactions(pageable);
        return ResponseEntity.ok(transactions);
    }

    /**
     * Process refund (admin)
     */
    @PostMapping("/refunds/{transactionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentTransactionDTO> refundPayment(
            @PathVariable Long transactionId,
            @Valid @RequestBody RefundRequest request) throws StripeException {
        log.info("POST /api/v1/admin/payments/refunds/{} - Processing refund", transactionId);
        PaymentTransactionDTO refundedTransaction = paymentService.refundPayment(transactionId, request);
        return ResponseEntity.ok(refundedTransaction);
    }
}
