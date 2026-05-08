package com.medibridge.payment.controller;

import com.medibridge.payment.dto.CheckoutRequest;
import com.medibridge.payment.dto.CheckoutResponse;
import com.medibridge.payment.dto.CreateInvoiceRequest;
import com.medibridge.payment.dto.InvoiceDTO;
import com.medibridge.payment.dto.PaymentTransactionDTO;
import com.medibridge.payment.service.PaymentService;
import com.stripe.exception.StripeException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Patient Payment APIs
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Create invoice for patient
     */
    @PostMapping("/invoices")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<InvoiceDTO> createInvoice(
            @Valid @RequestBody CreateInvoiceRequest request,
            Authentication authentication) {
        log.info("POST /api/v1/payments/invoices - Creating invoice");
        String patientId = extractPatientId(authentication);
        InvoiceDTO invoice = paymentService.createInvoice(request, patientId);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
    }

    /**
     * Get patient's invoices
     */
    @GetMapping("/invoices/me")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<Page<InvoiceDTO>> getMyInvoices(
            Pageable pageable,
            Authentication authentication) {
        log.info("GET /api/v1/payments/invoices/me - Fetching patient invoices");
        String patientId = extractPatientId(authentication);
        Page<InvoiceDTO> invoices = paymentService.getPatientInvoices(patientId, pageable);
        return ResponseEntity.ok(invoices);
    }

    /**
     * Get invoice by ID
     */
    @GetMapping("/invoices/{id}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<InvoiceDTO> getInvoice(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("GET /api/v1/payments/invoices/{} - Fetching invoice", id);
        InvoiceDTO invoice = paymentService.getInvoiceById(id);
        return ResponseEntity.ok(invoice);
    }

    /**
     * Initiate checkout (create Stripe Checkout Session)
     */
    @PostMapping("/checkout/{invoiceId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<CheckoutResponse> checkout(
            @PathVariable Long invoiceId,
            @RequestBody CheckoutRequest request,
            Authentication authentication) throws StripeException {
        log.info("POST /api/v1/payments/checkout/{} - Initiating checkout", invoiceId);
        String patientId = extractPatientId(authentication);
        CheckoutResponse response = paymentService.initiateCheckout(invoiceId, patientId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Create checkout link (create Stripe Checkout Session)
     */
    @PostMapping("/checkout-link")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<CheckoutResponse> createCheckoutLink(
            @Valid @RequestBody CheckoutRequest request,
            Authentication authentication) throws StripeException {
        log.info("POST /api/v1/payments/checkout-link - Creating checkout link for invoice: {}",
                request.getInvoiceId());
        String patientId = extractPatientId(authentication);
        CheckoutResponse response = paymentService.initiateCheckout(request.getInvoiceId(), patientId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Verify payment status for a specific resource (Appointment/Lab Order)
     */
    @PostMapping("/verify-status")
    public ResponseEntity<InvoiceDTO> verifyStatus(
            @RequestParam String type,
            @RequestParam String id) throws StripeException {
        log.info("POST /api/v1/payments/verify-status - Verifying status for type: {}, id: {}", type, id);
        // Normalize type
        String normalizedType = type;
        if ("booking".equalsIgnoreCase(type))
            normalizedType = "APPOINTMENT";
        if ("lab".equalsIgnoreCase(type))
            normalizedType = "LAB_ORDER";

        InvoiceDTO invoice = paymentService.verifyPaymentStatus(normalizedType, id);
        return ResponseEntity.ok(invoice);
    }

    /**
     * Get patient's payment transactions
     */
    @GetMapping("/transactions/me")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<Page<PaymentTransactionDTO>> getMyTransactions(
            Pageable pageable,
            Authentication authentication) {
        log.info("GET /api/v1/payments/transactions/me - Fetching patient transactions");
        String patientId = extractPatientId(authentication);
        Page<PaymentTransactionDTO> transactions = paymentService.getPatientTransactions(patientId, pageable);
        return ResponseEntity.ok(transactions);
    }

    /**
     * Extract patient ID from JWT token
     */
    private String extractPatientId(Authentication authentication) {
        // In a real implementation, extract from JWT token
        // For now, using a placeholder - should be implemented based on your JWT
        // structure
        return authentication.getName();
    }
}
