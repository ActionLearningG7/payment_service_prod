package com.medibridge.payment.repository;

import com.medibridge.payment.entity.PaymentTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Payment Transaction Repository
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    Optional<PaymentTransaction> findByStripePaymentIntentId(String stripePaymentIntentId);

    Page<PaymentTransaction> findByPatientId(String patientId, Pageable pageable);

    Page<PaymentTransaction> findByStatus(PaymentTransaction.PaymentStatus status, Pageable pageable);

    Page<PaymentTransaction> findAll(Pageable pageable);

    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.invoice.id = :invoiceId")
    Optional<PaymentTransaction> findByInvoiceId(@Param("invoiceId") Long invoiceId);
}
