package com.medibridge.payment.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment Transaction DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransactionDTO {
    private Long id;
    private Long patientId;
    private Long invoiceId;
    private String stripePaymentIntentId;
    private String stripeChargeId;
    private String status;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private String cardLastFour;
    private String cardBrand;
    private String failureReason;
    private LocalDateTime transactionDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
