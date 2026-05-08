package com.medibridge.payment.service;

import com.medibridge.payment.dto.*;
import com.medibridge.payment.entity.Invoice;
import com.medibridge.payment.entity.InvoiceItem;
import com.medibridge.payment.entity.PaymentTransaction;
import com.medibridge.payment.event.InvoicePaidEvent;
import com.medibridge.payment.event.PaymentEventPublisher;
import com.medibridge.payment.exception.PaymentException;
import com.medibridge.payment.exception.ResourceNotFoundException;
import com.medibridge.payment.mapper.InvoiceItemMapper;
import com.medibridge.payment.mapper.InvoiceMapper;
import com.medibridge.payment.mapper.PaymentTransactionMapper;
import com.medibridge.payment.repository.InvoiceItemRepository;
import com.medibridge.payment.repository.InvoiceRepository;
import com.medibridge.payment.repository.PaymentTransactionRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Payment Service - Core payment business logic
 */
@Slf4j
@Service
public class PaymentService {

        private final InvoiceRepository invoiceRepository;
        private final InvoiceItemRepository invoiceItemRepository;
        private final PaymentTransactionRepository paymentTransactionRepository;
        private final InvoiceMapper invoiceMapper;
        private final InvoiceItemMapper invoiceItemMapper;
        private final PaymentTransactionMapper paymentTransactionMapper;
        private final PaymentEventPublisher paymentEventPublisher;

        @Value("${stripe.publishable.key}")
        private String stripePublishableKey;

        public PaymentService(
                        InvoiceRepository invoiceRepository,
                        InvoiceItemRepository invoiceItemRepository,
                        PaymentTransactionRepository paymentTransactionRepository,
                        InvoiceMapper invoiceMapper,
                        InvoiceItemMapper invoiceItemMapper,
                        PaymentTransactionMapper paymentTransactionMapper,
                        PaymentEventPublisher paymentEventPublisher) {
                this.invoiceRepository = invoiceRepository;
                this.invoiceItemRepository = invoiceItemRepository;
                this.paymentTransactionRepository = paymentTransactionRepository;
                this.invoiceMapper = invoiceMapper;
                this.invoiceItemMapper = invoiceItemMapper;
                this.paymentTransactionMapper = paymentTransactionMapper;
                this.paymentEventPublisher = paymentEventPublisher;
        }

        /**
         * Create a new invoice
         */
        @Transactional
        public InvoiceDTO createInvoice(CreateInvoiceRequest request, String patientId) {
                log.info("Creating invoice for patient: {}", patientId);

                // Generate unique invoice number
                String invoiceNumber = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

                // Create invoice
                Invoice invoice = Invoice.builder()
                                .patientId(patientId)
                                .invoiceNumber(invoiceNumber)
                                .status(Invoice.InvoiceStatus.DRAFT)
                                .currency("EUR")
                                .description(request.getDescription())
                                .dueDate(request.getDueDate())
                                .paidAmount(BigDecimal.ZERO)
                                .serviceType(request.getServiceType())
                                .serviceRefId(request.getServiceRefId())
                                .build();

                // Add invoice items
                BigDecimal totalAmount = BigDecimal.ZERO;
                List<InvoiceItem> items = new java.util.ArrayList<>();

                for (CreateInvoiceRequest.CreateInvoiceItemRequest itemRequest : request.getItems()) {
                        BigDecimal itemTotal = itemRequest.getUnitPrice()
                                        .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                        totalAmount = totalAmount.add(itemTotal);

                        InvoiceItem item = InvoiceItem.builder()
                                        .invoice(invoice)
                                        .description(itemRequest.getDescription())
                                        .quantity(itemRequest.getQuantity())
                                        .unitPrice(itemRequest.getUnitPrice())
                                        .totalPrice(itemTotal)
                                        .category(itemRequest.getCategory())
                                        .build();

                        items.add(item);
                }

                invoice.setTotalAmount(totalAmount);
                Invoice savedInvoice = invoiceRepository.save(invoice);

                for (InvoiceItem item : items) {
                        item.setInvoice(savedInvoice);
                        invoiceItemRepository.save(item);
                }

                log.info("Invoice created with number: {} and total amount: {} EUR", invoiceNumber, totalAmount);
                return invoiceMapper.toDTO(savedInvoice);
        }

        /**
         * Get invoice by ID
         */
        public InvoiceDTO getInvoiceById(Long invoiceId) {
                Invoice invoice = invoiceRepository.findById(invoiceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Invoice not found with ID: " + invoiceId));
                return invoiceMapper.toDTO(invoice);
        }

        /**
         * Get patient invoices (paginated)
         */
        public Page<InvoiceDTO> getPatientInvoices(String patientId, Pageable pageable) {
                return invoiceRepository.findByPatientId(patientId, pageable)
                                .map(invoiceMapper::toDTO);
        }

        /**
         * Get all invoices (admin)
         */
        public Page<InvoiceDTO> getAllInvoices(Pageable pageable) {
                return invoiceRepository.findAll(pageable)
                                .map(invoiceMapper::toDTO);
        }

        /**
         * Create Stripe Checkout Session and initiate checkout
         */
        @Transactional
        public CheckoutResponse initiateCheckout(Long invoiceId, String patientId, CheckoutRequest request)
                        throws StripeException {
                log.info("Initiating checkout session for invoice: {}", invoiceId);

                Invoice invoice = invoiceRepository.findById(invoiceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Invoice not found with ID: " + invoiceId));

                // Verify invoice belongs to patient
                if (!invoice.getPatientId().equals(patientId)) {
                        throw new PaymentException("Invoice does not belong to this patient");
                }

                // Check if invoice is already paid
                if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
                        throw new PaymentException("Invoice is already paid");
                }

                // Create Session line item
                SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                                SessionCreateParams.LineItem.PriceData.builder()
                                                                .setCurrency("eur")
                                                                .setUnitAmount(convertEurToStripeAmount(
                                                                                invoice.getTotalAmount()))
                                                                .setProductData(
                                                                                SessionCreateParams.LineItem.PriceData.ProductData
                                                                                                .builder()
                                                                                                .setName(invoice.getDescription() != null
                                                                                                                ? invoice.getDescription()
                                                                                                                : "Health Service Fee")
                                                                                                .setDescription("Invoice #"
                                                                                                                + invoice.getInvoiceNumber())
                                                                                                .build())
                                                                .build())
                                .build();

                // Create Checkout Session
                SessionCreateParams params = SessionCreateParams.builder()
                                .setMode(SessionCreateParams.Mode.PAYMENT)
                                .setSuccessUrl(request.getSuccessUrl())
                                .setCancelUrl(request.getCancelUrl())
                                .addLineItem(lineItem)
                                .putMetadata("invoiceId", invoiceId.toString())
                                .putMetadata("patientId", patientId)
                                .putMetadata("invoiceNumber", invoice.getInvoiceNumber())
                                .build();

                Session session = Session.create(params);

                // Update invoice
                invoice.setStatus(Invoice.InvoiceStatus.PAYMENT_PROCESSING);
                invoice.setStripeSessionId(session.getId());
                invoiceRepository.save(invoice);

                log.info("Checkout Session created: {} for invoice: {}", session.getId(), invoiceId);

                return CheckoutResponse.builder()
                                .status("REDIRECT_REQUIRED")
                                .checkoutUrl(session.getUrl())
                                .successUrl(request.getSuccessUrl())
                                .cancelUrl(request.getCancelUrl())
                                .build();
        }

        /**
         * Confirm payment (called after webhook confirmation)
         */
        @Transactional
        public InvoiceDTO confirmPayment(String stripePaymentIntentId, Long invoiceId) {
                log.info("Confirming payment for PaymentIntent: {} (Invoice: {})", stripePaymentIntentId, invoiceId);

                Invoice invoice = invoiceRepository.findById(invoiceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Invoice not found with ID: " + invoiceId));

                // Find or create transaction
                PaymentTransaction transaction = paymentTransactionRepository
                                .findByStripePaymentIntentId(stripePaymentIntentId)
                                .orElseGet(() -> {
                                        log.info("Creating new transaction record for PaymentIntent: {}",
                                                        stripePaymentIntentId);
                                        PaymentTransaction newTransaction = PaymentTransaction.builder()
                                                        .patientId(invoice.getPatientId())
                                                        .invoice(invoice)
                                                        .stripePaymentIntentId(stripePaymentIntentId)
                                                        .status(PaymentTransaction.PaymentStatus.PENDING)
                                                        .amount(invoice.getTotalAmount())
                                                        .currency("EUR")
                                                        .build();
                                        return paymentTransactionRepository.save(newTransaction);
                                });

                // Mark invoice as paid
                invoice.setStatus(Invoice.InvoiceStatus.PAID);
                invoice.setPaidDate(LocalDateTime.now());
                invoice.setPaidAmount(invoice.getTotalAmount());
                invoice.setStripePaymentIntentId(stripePaymentIntentId);
                Invoice savedInvoice = invoiceRepository.save(invoice);

                // Update transaction
                transaction.setStatus(PaymentTransaction.PaymentStatus.SUCCEEDED);
                transaction.setTransactionDate(LocalDateTime.now());
                paymentTransactionRepository.save(transaction);

                // Publish Kafka event
                InvoicePaidEvent event = InvoicePaidEvent.builder()
                                .invoiceId(invoice.getId())
                                .patientId(invoice.getPatientId())
                                .invoiceNumber(invoice.getInvoiceNumber())
                                .amount(invoice.getTotalAmount())
                                .currency(invoice.getCurrency())
                                .stripePaymentIntentId(stripePaymentIntentId)
                                .paymentTransactionId(transaction.getId())
                                .paidAt(LocalDateTime.now())
                                .source("PAYMENT_SERVICE")
                                .serviceType(invoice.getServiceType())
                                .serviceRefId(invoice.getServiceRefId())
                                .build();

                paymentEventPublisher.publishInvoicePaidEvent(event);

                log.info("Invoice {} marked as paid", invoice.getInvoiceNumber());
                return invoiceMapper.toDTO(savedInvoice);
        }

        /**
         * Verify payment status and trigger update if needed.
         * This is called by the frontend success page to ensure immediate update.
         */
        @Transactional
        public InvoiceDTO verifyPaymentStatus(String serviceType, String serviceRefId) throws StripeException {
                log.info("Verifying payment status for {} : {}", serviceType, serviceRefId);

                Invoice invoice = invoiceRepository.findByServiceTypeAndServiceRefId(serviceType, serviceRefId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Invoice not found for the given resource"));

                if (invoice.getStatus() == Invoice.InvoiceStatus.PAID) {
                        return invoiceMapper.toDTO(invoice);
                }

                // If not paid, check Stripe session status
                if (invoice.getStripeSessionId() != null) {
                        Session session = Session.retrieve(invoice.getStripeSessionId());
                        log.info("Stripe Session status: {}", session.getPaymentStatus());

                        if ("paid".equals(session.getPaymentStatus())) {
                                String paymentIntentId = session.getPaymentIntent();
                                if (paymentIntentId == null) {
                                        // Sometimes paymentIntentId is in the session metadata or we have to wait,
                                        // but usually it's there if paid.
                                        // If it's null, we'll use a placeholder or try to find it.
                                        log.warn("PaymentIntent ID is null in paid session {}", session.getId());
                                        paymentIntentId = "PI_FROM_SESSION_" + session.getId();
                                }
                                return confirmPayment(paymentIntentId, invoice.getId());
                        }
                }

                return invoiceMapper.toDTO(invoice);
        }

        /**
         * Get patient transactions
         */
        public Page<PaymentTransactionDTO> getPatientTransactions(String patientId, Pageable pageable) {
                return paymentTransactionRepository.findByPatientId(patientId, pageable)
                                .map(paymentTransactionMapper::toDTO);
        }

        /**
         * Get all transactions (admin)
         */
        public Page<PaymentTransactionDTO> getAllTransactions(Pageable pageable) {
                return paymentTransactionRepository.findAll(pageable)
                                .map(paymentTransactionMapper::toDTO);
        }

        /**
         * Refund payment
         */
        @Transactional
        public PaymentTransactionDTO refundPayment(Long transactionId, RefundRequest request) throws StripeException {
                log.info("Processing refund for transaction: {}", transactionId);

                PaymentTransaction transaction = paymentTransactionRepository.findById(transactionId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Transaction not found with ID: " + transactionId));

                if (transaction.getStatus() != PaymentTransaction.PaymentStatus.SUCCEEDED) {
                        throw new PaymentException("Can only refund succeeded transactions");
                }

                // Create refund via Stripe
                PaymentIntent paymentIntent = PaymentIntent.retrieve(transaction.getStripePaymentIntentId());

                // Check for latest charge
                String chargeId = paymentIntent.getLatestCharge();
                if (chargeId == null || chargeId.isEmpty()) {
                        throw new PaymentException("No charge found for this payment intent to refund");
                }

                // For full refund, refund the charge directly
                if (request.getAmount().compareTo(transaction.getAmount()) == 0) {
                        com.stripe.model.Refund.create(
                                        com.stripe.param.RefundCreateParams.builder()
                                                        .setCharge(chargeId)
                                                        .build());
                } else {
                        // Partial refund
                        com.stripe.model.Refund.create(
                                        com.stripe.param.RefundCreateParams.builder()
                                                        .setCharge(chargeId)
                                                        .setAmount(convertEurToStripeAmount(request.getAmount()))
                                                        .build());
                }

                // Update transaction status
                transaction.setStatus(PaymentTransaction.PaymentStatus.REFUNDED);
                paymentTransactionRepository.save(transaction);

                // Update invoice if this was full refund
                if (request.getAmount().compareTo(transaction.getAmount()) == 0) {
                        Invoice invoice = transaction.getInvoice();
                        invoice.setStatus(Invoice.InvoiceStatus.CANCELLED);
                        invoiceRepository.save(invoice);
                }

                log.info("Refund processed for transaction: {}", transactionId);
                return paymentTransactionMapper.toDTO(transaction);
        }

        /**
         * Convert EUR to Stripe amount (cents)
         */
        private Long convertEurToStripeAmount(BigDecimal eurAmount) {
                return eurAmount.multiply(BigDecimal.valueOf(100)).longValue();
        }
}
