package com.medibridge.payment.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Kafka Event Publisher Service
 */
@Slf4j
@Service
public class PaymentEventPublisher {

    private final KafkaTemplate<String, InvoicePaidEvent> kafkaTemplate;
    private static final String INVOICE_PAID_TOPIC = "invoice.paid";

    public PaymentEventPublisher(KafkaTemplate<String, InvoicePaidEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishInvoicePaidEvent(InvoicePaidEvent event) {
        log.info("Publishing invoice paid event for invoice: {}", event.getInvoiceId());
        kafkaTemplate.send(INVOICE_PAID_TOPIC, event.getInvoiceId().toString(), event);
    }
}
