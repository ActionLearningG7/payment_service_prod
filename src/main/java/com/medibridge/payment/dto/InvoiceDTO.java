package com.medibridge.payment.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Invoice Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDTO {
    private Long id;
    private String patientId;
    private String invoiceNumber;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private String currency;
    private String description;
    private String stripePaymentIntentId;
    private LocalDateTime dueDate;
    private LocalDateTime paidDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
