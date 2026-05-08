package com.medibridge.payment.mapper;

import com.medibridge.payment.dto.InvoiceDTO;
import com.medibridge.payment.entity.Invoice;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-29T23:32:23+0100",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260128-0750, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class InvoiceMapperImpl implements InvoiceMapper {

    @Override
    public InvoiceDTO toDTO(Invoice invoice) {
        if ( invoice == null ) {
            return null;
        }

        InvoiceDTO.InvoiceDTOBuilder invoiceDTO = InvoiceDTO.builder();

        invoiceDTO.createdAt( invoice.getCreatedAt() );
        invoiceDTO.currency( invoice.getCurrency() );
        invoiceDTO.description( invoice.getDescription() );
        invoiceDTO.dueDate( invoice.getDueDate() );
        invoiceDTO.id( invoice.getId() );
        invoiceDTO.invoiceNumber( invoice.getInvoiceNumber() );
        invoiceDTO.paidAmount( invoice.getPaidAmount() );
        invoiceDTO.paidDate( invoice.getPaidDate() );
        invoiceDTO.patientId( invoice.getPatientId() );
        invoiceDTO.stripePaymentIntentId( invoice.getStripePaymentIntentId() );
        invoiceDTO.totalAmount( invoice.getTotalAmount() );
        invoiceDTO.updatedAt( invoice.getUpdatedAt() );

        invoiceDTO.status( invoice.getStatus().toString() );

        return invoiceDTO.build();
    }

    @Override
    public Invoice toEntity(InvoiceDTO invoiceDTO) {
        if ( invoiceDTO == null ) {
            return null;
        }

        Invoice.InvoiceBuilder invoice = Invoice.builder();

        invoice.createdAt( invoiceDTO.getCreatedAt() );
        invoice.currency( invoiceDTO.getCurrency() );
        invoice.description( invoiceDTO.getDescription() );
        invoice.dueDate( invoiceDTO.getDueDate() );
        invoice.id( invoiceDTO.getId() );
        invoice.invoiceNumber( invoiceDTO.getInvoiceNumber() );
        invoice.paidAmount( invoiceDTO.getPaidAmount() );
        invoice.paidDate( invoiceDTO.getPaidDate() );
        invoice.patientId( invoiceDTO.getPatientId() );
        invoice.stripePaymentIntentId( invoiceDTO.getStripePaymentIntentId() );
        invoice.totalAmount( invoiceDTO.getTotalAmount() );
        invoice.updatedAt( invoiceDTO.getUpdatedAt() );

        invoice.status( com.medibridge.payment.entity.Invoice.InvoiceStatus.valueOf(invoiceDTO.getStatus()) );

        return invoice.build();
    }
}
