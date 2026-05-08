package com.medibridge.payment.dto;

import lombok.*;

/**
 * Checkout Response DTO - Contains Stripe PaymentIntent details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {
    private String stripePaymentIntentId;
    private String clientSecret;
    private String publishableKey;
    private String status;
    private String successUrl;
    private String cancelUrl;
    private String checkoutUrl;
}
