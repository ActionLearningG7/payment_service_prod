package com.medibridge.payment.mapper;

import com.medibridge.payment.dto.InvoiceItemDTO;
import com.medibridge.payment.entity.InvoiceItem;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-29T23:32:25+0100",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.45.0.v20260128-0750, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class InvoiceItemMapperImpl implements InvoiceItemMapper {

    @Override
    public InvoiceItemDTO toDTO(InvoiceItem invoiceItem) {
        if ( invoiceItem == null ) {
            return null;
        }

        InvoiceItemDTO.InvoiceItemDTOBuilder invoiceItemDTO = InvoiceItemDTO.builder();

        invoiceItemDTO.category( invoiceItem.getCategory() );
        invoiceItemDTO.description( invoiceItem.getDescription() );
        invoiceItemDTO.id( invoiceItem.getId() );
        invoiceItemDTO.quantity( invoiceItem.getQuantity() );
        invoiceItemDTO.totalPrice( invoiceItem.getTotalPrice() );
        invoiceItemDTO.unitPrice( invoiceItem.getUnitPrice() );

        return invoiceItemDTO.build();
    }

    @Override
    public InvoiceItem toEntity(InvoiceItemDTO invoiceItemDTO) {
        if ( invoiceItemDTO == null ) {
            return null;
        }

        InvoiceItem.InvoiceItemBuilder invoiceItem = InvoiceItem.builder();

        invoiceItem.category( invoiceItemDTO.getCategory() );
        invoiceItem.description( invoiceItemDTO.getDescription() );
        invoiceItem.id( invoiceItemDTO.getId() );
        invoiceItem.quantity( invoiceItemDTO.getQuantity() );
        invoiceItem.totalPrice( invoiceItemDTO.getTotalPrice() );
        invoiceItem.unitPrice( invoiceItemDTO.getUnitPrice() );

        return invoiceItem.build();
    }
}
