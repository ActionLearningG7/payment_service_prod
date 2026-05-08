package com.medibridge.payment.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Invoice Paid Event - Published when invoice is marked as paid
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePaidEvent {
    private Long invoiceId;
    private String patientId;
    private String invoiceNumber;
    private BigDecimal amount;
    private String currency;
    private String stripePaymentIntentId;
    private Long paymentTransactionId;
    private LocalDateTime paidAt;
    private String source; // "PAYMENT_SERVICE"
    private String serviceType;
    private String serviceRefId;
}
