package com.carrental.core.services;

import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.domain.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceService {
    Invoice createFromReservation(Long reservationId);
    Invoice updateInvoice(Invoice invoice);
    Optional<Invoice> findById(Long id);
    Optional<Invoice> findByInvoiceNumber(String number);
    List<Invoice> findAll();
    List<Invoice> findByReservationId(Long reservationId);
    List<Invoice> findByStatus(InvoiceStatus status);
    List<Invoice> findOverdue();
    List<Invoice> searchByKeyword(String keyword);
    Invoice markAsPaid(Long invoiceId, PaymentMethod method, LocalDate paymentDate);
    Invoice sendInvoice(Long invoiceId);
    void cancelInvoice(Long invoiceId);
    void deleteInvoice(Long id);
    BigDecimal getRevenueForMonth(int year, int month);
    BigDecimal getTotalRevenue();
    long countByStatus(InvoiceStatus status);
}
