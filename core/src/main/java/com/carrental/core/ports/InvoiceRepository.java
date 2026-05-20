package com.carrental.core.ports;

import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository {
    Invoice save(Invoice invoice);
    Optional<Invoice> findById(Long id);
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    List<Invoice> findAll();
    List<Invoice> findByReservationId(Long reservationId);
    List<Invoice> findByStatus(InvoiceStatus status);
    List<Invoice> findOverdue();
    List<Invoice> findByIssueDateBetween(LocalDate start, LocalDate end);
    List<Invoice> searchByKeyword(String keyword);
    void deleteById(Long id);
    BigDecimal sumTotalByStatusAndDateRange(InvoiceStatus status, LocalDate start, LocalDate end);
    long countByStatus(InvoiceStatus status);

    /** Count of existing invoice_number values starting with the given prefix (e.g. "INV-202605-"). */
    long countByInvoiceNumberStartingWith(String prefix);
}
