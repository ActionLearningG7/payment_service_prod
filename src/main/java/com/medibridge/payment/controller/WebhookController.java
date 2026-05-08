package com.medibridge.payment.controller;

import com.medibridge.payment.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Stripe Webhook Controller - Handles Stripe events
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final PaymentService paymentService;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    public WebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Handle Stripe webhook events
     */
    @PostMapping("/stripe")
    public ResponseEntity<Map<String, Object>> handleStripeEvent(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        try {
            // Verify webhook signature
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            log.info("Received Stripe event: {}", event.getType());

            // Handle different event types
            switch (event.getType()) {
                case "payment_intent.succeeded":
                    handlePaymentIntentSucceeded(event);
                    break;
                case "checkout.session.completed":
                    handleCheckoutSessionCompleted(event);
                    break;
                case "payment_intent.payment_failed":
                    handlePaymentIntentFailed(event);
                    break;
                case "charge.refunded":
                    handleChargeRefunded(event);
                    break;
                default:
                    log.warn("Unhandled event type: {}", event.getType());
            }

            return ResponseEntity.ok(Map.of("status", "success", "received", true));

        } catch (SignatureVerificationException e) {
            log.error("Invalid webhook signature: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid signature"));
        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Webhook processing failed"));
        }
    }

    /**
     * Handle payment_intent.succeeded event
     */
    private void handlePaymentIntentSucceeded(Event event) {
        log.info("Payment intent succeeded");

        try {
            EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
            PaymentIntent paymentIntent = (PaymentIntent) deserializer.getObject().orElse(null);

            if (paymentIntent != null) {
                String paymentIntentId = paymentIntent.getId();
                String invoiceIdStr = paymentIntent.getMetadata().get("invoiceId");

                if (invoiceIdStr == null || invoiceIdStr.isEmpty()) {
                    log.error("No invoiceId found in PaymentIntent metadata: {}", paymentIntentId);
                    return;
                }

                Long invoiceId = Long.parseLong(invoiceIdStr);
                log.info("Processing successful payment: {} for invoice: {}", paymentIntentId, invoiceId);
                paymentService.confirmPayment(paymentIntentId, invoiceId);
            }
        } catch (Exception e) {
            log.error("Error handling payment_intent.succeeded: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle checkout.session.completed event
     */
    private void handleCheckoutSessionCompleted(Event event) {
        log.info("Checkout session completed");

        try {
            EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
            Session session = (Session) deserializer.getObject().orElse(null);

            if (session != null) {
                String paymentIntentId = session.getPaymentIntent();
                String invoiceIdStr = session.getMetadata().get("invoiceId");

                if (invoiceIdStr == null || invoiceIdStr.isEmpty()) {
                    log.error("No invoiceId found in Session metadata: {}", session.getId());
                    return;
                }

                Long invoiceId = Long.parseLong(invoiceIdStr);
                log.info("Processing successful checkout: {} for invoice: {}", paymentIntentId, invoiceId);
                paymentService.confirmPayment(paymentIntentId, invoiceId);
            }
        } catch (Exception e) {
            log.error("Error handling checkout.session.completed: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle payment_intent.payment_failed event
     */
    private void handlePaymentIntentFailed(Event event) {
        log.info("Payment intent failed");

        try {
            EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
            PaymentIntent paymentIntent = (PaymentIntent) deserializer.getObject().orElse(null);

            if (paymentIntent != null) {
                String paymentIntentId = paymentIntent.getId();
                log.error("Payment failed for PaymentIntent: {}", paymentIntentId);
                // You can implement additional logic here to handle failed payments
                // e.g., send notification to patient, update invoice status, etc.
            }
        } catch (Exception e) {
            log.error("Error handling payment_intent.payment_failed: {}", e.getMessage(), e);
        }
    }

    /**
     * Handle charge.refunded event
     */
    private void handleChargeRefunded(Event event) {
        log.info("Charge refunded");

        try {
            EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
            com.stripe.model.Charge charge = (com.stripe.model.Charge) deserializer.getObject().orElse(null);

            if (charge != null) {
                String chargeId = charge.getId();
                log.info("Processing refund for charge: {}", chargeId);
                // You can implement additional logic here to handle refunds
            }
        } catch (Exception e) {
            log.error("Error handling charge.refunded: {}", e.getMessage(), e);
        }
    }
}
