package com.medibridge.payment.mapper;

import com.medibridge.payment.dto.PaymentTransactionDTO;
import com.medibridge.payment.entity.Invoice;
import com.medibridge.payment.entity.PaymentTransaction;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-29T23:32:25+0100",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260128-0750, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class PaymentTransactionMapperImpl implements PaymentTransactionMapper {

    @Override
    public PaymentTransactionDTO toDTO(PaymentTransaction paymentTransaction) {
        if ( paymentTransaction == null ) {
            return null;
        }

        PaymentTransactionDTO.PaymentTransactionDTOBuilder paymentTransactionDTO = PaymentTransactionDTO.builder();

        paymentTransactionDTO.invoiceId( paymentTransactionInvoiceId( paymentTransaction ) );
        paymentTransactionDTO.amount( paymentTransaction.getAmount() );
        paymentTransactionDTO.cardBrand( paymentTransaction.getCardBrand() );
        paymentTransactionDTO.cardLastFour( paymentTransaction.getCardLastFour() );
        paymentTransactionDTO.createdAt( paymentTransaction.getCreatedAt() );
        paymentTransactionDTO.currency( paymentTransaction.getCurrency() );
        paymentTransactionDTO.failureReason( paymentTransaction.getFailureReason() );
        paymentTransactionDTO.id( paymentTransaction.getId() );
        if ( paymentTransaction.getPatientId() != null ) {
            paymentTransactionDTO.patientId( Long.parseLong( paymentTransaction.getPatientId() ) );
        }
        paymentTransactionDTO.paymentMethod( paymentTransaction.getPaymentMethod() );
        paymentTransactionDTO.stripeChargeId( paymentTransaction.getStripeChargeId() );
        paymentTransactionDTO.stripePaymentIntentId( paymentTransaction.getStripePaymentIntentId() );
        paymentTransactionDTO.transactionDate( paymentTransaction.getTransactionDate() );
        paymentTransactionDTO.updatedAt( paymentTransaction.getUpdatedAt() );

        paymentTransactionDTO.status( paymentTransaction.getStatus().toString() );

        return paymentTransactionDTO.build();
    }

    @Override
    public PaymentTransaction toEntity(PaymentTransactionDTO paymentTransactionDTO) {
        if ( paymentTransactionDTO == null ) {
            return null;
        }

        PaymentTransaction.PaymentTransactionBuilder paymentTransaction = PaymentTransaction.builder();

        paymentTransaction.invoice( paymentTransactionDTOToInvoice( paymentTransactionDTO ) );
        paymentTransaction.amount( paymentTransactionDTO.getAmount() );
        paymentTransaction.cardBrand( paymentTransactionDTO.getCardBrand() );
        paymentTransaction.cardLastFour( paymentTransactionDTO.getCardLastFour() );
        paymentTransaction.createdAt( paymentTransactionDTO.getCreatedAt() );
        paymentTransaction.currency( paymentTransactionDTO.getCurrency() );
        paymentTransaction.failureReason( paymentTransactionDTO.getFailureReason() );
        paymentTransaction.id( paymentTransactionDTO.getId() );
        if ( paymentTransactionDTO.getPatientId() != null ) {
            paymentTransaction.patientId( String.valueOf( paymentTransactionDTO.getPatientId() ) );
        }
        paymentTransaction.paymentMethod( paymentTransactionDTO.getPaymentMethod() );
        paymentTransaction.stripeChargeId( paymentTransactionDTO.getStripeChargeId() );
        paymentTransaction.stripePaymentIntentId( paymentTransactionDTO.getStripePaymentIntentId() );
        paymentTransaction.transactionDate( paymentTransactionDTO.getTransactionDate() );
        paymentTransaction.updatedAt( paymentTransactionDTO.getUpdatedAt() );

        paymentTransaction.status( com.medibridge.payment.entity.PaymentTransaction.PaymentStatus.valueOf(paymentTransactionDTO.getStatus()) );

        return paymentTransaction.build();
    }

    private Long paymentTransactionInvoiceId(PaymentTransaction paymentTransaction) {
        if ( paymentTransaction == null ) {
            return null;
        }
        Invoice invoice = paymentTransaction.getInvoice();
        if ( invoice == null ) {
            return null;
        }
        Long id = invoice.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    protected Invoice paymentTransactionDTOToInvoice(PaymentTransactionDTO paymentTransactionDTO) {
        if ( paymentTransactionDTO == null ) {
            return null;
        }

        Invoice.InvoiceBuilder invoice = Invoice.builder();

        invoice.id( paymentTransactionDTO.getInvoiceId() );

        return invoice.build();
    }
}
