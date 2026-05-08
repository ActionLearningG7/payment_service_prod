package com.medibridge.payment.repository;

import com.medibridge.payment.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Invoice Repository
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    Page<Invoice> findByPatientId(String patientId, Pageable pageable);

    Page<Invoice> findByStatus(Invoice.InvoiceStatus status, Pageable pageable);

    Page<Invoice> findAll(Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.patientId = :patientId AND i.status = :status")
    Page<Invoice> findByPatientIdAndStatus(@Param("patientId") String patientId,
            @Param("status") Invoice.InvoiceStatus status,
            Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.dueDate < :now AND i.status = 'PENDING_PAYMENT'")
    Page<Invoice> findOverdueInvoices(@Param("now") LocalDateTime now, Pageable pageable);

    Long countPaidInvoicesByPatientId(@Param("patientId") String patientId);

    Optional<Invoice> findByServiceTypeAndServiceRefId(String serviceType, String serviceRefId);
}
