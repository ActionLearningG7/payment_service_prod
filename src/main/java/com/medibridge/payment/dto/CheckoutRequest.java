package com.medibridge.payment.dto;

import lombok.*;

/**
 * Checkout Request DTO - Initiates Stripe PaymentIntent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    private Long invoiceId;
    private String successUrl;
    private String cancelUrl;
}
