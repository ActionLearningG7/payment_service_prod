package com.medibridge.payment.mapper;

import com.medibridge.payment.dto.PaymentTransactionDTO;
import com.medibridge.payment.entity.PaymentTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Payment Transaction Mapper
 */
@Mapper(componentModel = "spring")
public interface PaymentTransactionMapper {

    @Mapping(target = "invoiceId", source = "invoice.id")
    @Mapping(target = "status", expression = "java(paymentTransaction.getStatus().toString())")
    PaymentTransactionDTO toDTO(PaymentTransaction paymentTransaction);

    @Mapping(target = "invoice.id", source = "invoiceId")
    @Mapping(target = "status", expression = "java(com.medibridge.payment.entity.PaymentTransaction.PaymentStatus.valueOf(paymentTransactionDTO.getStatus()))")
    PaymentTransaction toEntity(PaymentTransactionDTO paymentTransactionDTO);
}
