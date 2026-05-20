package com.carrental.infrastructure.persistence;

import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.enums.ReservationStatus;
import com.carrental.core.ports.ReservationRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaReservationRepository extends JpaRepository<Reservation, Long>, ReservationRepository {

    Optional<Reservation> findByReservationNumber(String reservationNumber);

    List<Reservation> findByCustomerId(Long customerId);

    List<Reservation> findByVehicleId(Long vehicleId);

    List<Reservation> findByStatus(ReservationStatus status);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.startDate >= :startDate AND r.endDate <= :endDate
            """)
    List<Reservation> findByDateRange(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.startDate <= :date AND r.endDate >= :date
            AND r.status = 'ACTIVE'
            """)
    List<Reservation> findActiveOnDate(@Param("date") LocalDate date);

    @Query("""
            SELECT r FROM Reservation r
            LEFT JOIN r.customer c
            LEFT JOIN r.vehicle v
            WHERE LOWER(r.reservationNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.make) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.model) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Reservation> searchByKeyword(@Param("keyword") String keyword);

    long countByStatus(ReservationStatus status);

    long countByReservationNumberStartingWith(String prefix);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.vehicle.id = :vehicleId
            AND r.status NOT IN ('CANCELLED', 'COMPLETED')
            AND r.startDate < :endDate
            AND r.endDate > :startDate
            AND (:excludeId IS NULL OR r.id != :excludeId)
            """)
    boolean hasConflict(@Param("vehicleId") Long vehicleId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate,
                         @Param("excludeId") Long excludeReservationId);
}
