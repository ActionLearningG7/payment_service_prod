package com.medibridge.payment.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * Invoice Item DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceItemDTO {
    private Long id;
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String category;
}
