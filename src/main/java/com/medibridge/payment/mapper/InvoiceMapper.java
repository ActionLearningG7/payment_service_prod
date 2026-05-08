package com.medibridge.payment.mapper;

import com.medibridge.payment.dto.InvoiceDTO;
import com.medibridge.payment.entity.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Invoice Mapper
 */
@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    @Mapping(target = "status", expression = "java(invoice.getStatus().toString())")
    InvoiceDTO toDTO(Invoice invoice);

    @Mapping(target = "status", expression = "java(com.medibridge.payment.entity.Invoice.InvoiceStatus.valueOf(invoiceDTO.getStatus()))")
    Invoice toEntity(InvoiceDTO invoiceDTO);
}
