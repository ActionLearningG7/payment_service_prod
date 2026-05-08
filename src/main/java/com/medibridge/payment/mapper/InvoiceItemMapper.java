package com.medibridge.payment.mapper;

import com.medibridge.payment.dto.InvoiceItemDTO;
import com.medibridge.payment.entity.InvoiceItem;
import org.mapstruct.Mapper;

/**
 * Invoice Item Mapper
 */
@Mapper(componentModel = "spring")
public interface InvoiceItemMapper {

    InvoiceItemDTO toDTO(InvoiceItem invoiceItem);

    InvoiceItem toEntity(InvoiceItemDTO invoiceItemDTO);
}
