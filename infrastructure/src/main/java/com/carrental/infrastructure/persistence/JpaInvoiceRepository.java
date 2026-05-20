package com.carrental.infrastructure.persistence;

import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.enums.InvoiceStatus;
import com.carrental.core.ports.InvoiceRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaInvoiceRepository extends JpaRepository<Invoice, Long>, InvoiceRepository {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByReservationId(Long reservationId);

    List<Invoice> findByStatus(InvoiceStatus status);

    @Query("""
            SELECT i FROM Invoice i
            WHERE i.status NOT IN ('PAID', 'CANCELLED')
            AND i.dueDate < CURRENT_DATE
            """)
    List<Invoice> findOverdue();

    @Query("""
            SELECT i FROM Invoice i
            WHERE i.issueDate >= :start AND i.issueDate <= :end
            """)
    List<Invoice> findByIssueDateBetween(@Param("start") LocalDate start,
                                          @Param("end") LocalDate end);

    @Query("""
            SELECT i FROM Invoice i
            LEFT JOIN i.reservation r
            LEFT JOIN r.customer c
            WHERE LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Invoice> searchByKeyword(@Param("keyword") String keyword);

    @Query("""
            SELECT COALESCE(SUM(i.total), 0) FROM Invoice i
            WHERE i.status = :status
            AND i.issueDate >= :start
            AND i.issueDate <= :end
            """)
    BigDecimal sumTotalByStatusAndDateRange(@Param("status") InvoiceStatus status,
                                             @Param("start") LocalDate start,
                                             @Param("end") LocalDate end);

    long countByStatus(InvoiceStatus status);

    long countByInvoiceNumberStartingWith(String prefix);
}
