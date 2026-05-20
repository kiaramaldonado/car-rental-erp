package com.carrental.core.services.impl;

import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.InvoiceItem;
import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.domain.enums.PaymentMethod;
import com.carrental.core.ports.InvoiceRepository;
import com.carrental.core.ports.ReservationRepository;
import com.carrental.core.services.InvoiceService;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public Invoice createFromReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        Invoice invoice = Invoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .reservation(reservation)
                .issueDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(30))
                .status(InvoiceStatus.DRAFT)
                .taxRate(new BigDecimal("0.07"))   // IGIC general — Canarias
                .build();

        InvoiceItem rentalItem = InvoiceItem.builder()
                .invoice(invoice)
                .description("Alquiler de vehículo: " + reservation.getVehicle().getFullName()
                        + " (" + reservation.getTotalDays() + " días)")
                .quantity(BigDecimal.valueOf(reservation.getTotalDays()))
                .unitPrice(reservation.getDailyRate())
                .amount(reservation.getDailyRate().multiply(BigDecimal.valueOf(reservation.getTotalDays())))
                .build();

        invoice.getItems().add(rentalItem);

        if (reservation.getExtraCharges() != null && reservation.getExtraCharges().compareTo(BigDecimal.ZERO) > 0) {
            InvoiceItem extraItem = InvoiceItem.builder()
                    .invoice(invoice)
                    .description("Cargos adicionales")
                    .quantity(BigDecimal.ONE)
                    .unitPrice(reservation.getExtraCharges())
                    .amount(reservation.getExtraCharges())
                    .build();
            invoice.getItems().add(extraItem);
        }

        if (reservation.getDiscountAmount() != null && reservation.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            InvoiceItem discountItem = InvoiceItem.builder()
                    .invoice(invoice)
                    .description("Descuento")
                    .quantity(BigDecimal.ONE)
                    .unitPrice(reservation.getDiscountAmount().negate())
                    .amount(reservation.getDiscountAmount().negate())
                    .build();
            invoice.getItems().add(discountItem);
        }

        invoice.recalculate();
        return invoiceRepository.save(invoice);
    }

    @Override
    public Invoice updateInvoice(Invoice invoice) {
        if (invoice.getId() == null) {
            throw new IllegalArgumentException("Invoice ID must not be null for update.");
        }
        invoice.recalculate();
        return invoiceRepository.save(invoice);
    }

    @Override
    public Optional<Invoice> findById(Long id) {
        return invoiceRepository.findById(id);
    }

    @Override
    public Optional<Invoice> findByInvoiceNumber(String number) {
        return invoiceRepository.findByInvoiceNumber(number);
    }

    @Override
    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    @Override
    public List<Invoice> findByReservationId(Long reservationId) {
        return invoiceRepository.findByReservationId(reservationId);
    }

    @Override
    public List<Invoice> findByStatus(InvoiceStatus status) {
        return invoiceRepository.findByStatus(status);
    }

    @Override
    public List<Invoice> findOverdue() {
        return invoiceRepository.findOverdue();
    }

    @Override
    public List<Invoice> searchByKeyword(String keyword) {
        return invoiceRepository.searchByKeyword(keyword);
    }

    @Override
    public Invoice markAsPaid(Long invoiceId, PaymentMethod method, LocalDate paymentDate) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceId));
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalStateException("Cannot pay a cancelled invoice.");
        }
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaymentMethod(method);
        invoice.setPaymentDate(paymentDate != null ? paymentDate : LocalDate.now());
        return invoiceRepository.save(invoice);
    }

    @Override
    public Invoice sendInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceId));
        invoice.setStatus(InvoiceStatus.SENT);
        return invoiceRepository.save(invoice);
    }

    @Override
    public void cancelInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceId));
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot cancel a paid invoice. Use refund instead.");
        }
        invoice.setStatus(InvoiceStatus.CANCELLED);
        invoiceRepository.save(invoice);
    }

    @Override
    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }

    @Override
    public BigDecimal getRevenueForMonth(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        BigDecimal result = invoiceRepository.sumTotalByStatusAndDateRange(InvoiceStatus.PAID, start, end);
        return result != null ? result : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getTotalRevenue() {
        BigDecimal result = invoiceRepository.sumTotalByStatusAndDateRange(
                InvoiceStatus.PAID, LocalDate.of(2000, 1, 1), LocalDate.now());
        return result != null ? result : BigDecimal.ZERO;
    }

    @Override
    public long countByStatus(InvoiceStatus status) {
        return invoiceRepository.countByStatus(status);
    }

    /**
     * Sequential per-month number from the DB. Format: INV-YYYYMM-NNNN.
     */
    private String generateInvoiceNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String prefix = "INV-" + date + "-";
        long next = invoiceRepository.countByInvoiceNumberStartingWith(prefix) + 1;
        return prefix + String.format("%04d", next);
    }
}
