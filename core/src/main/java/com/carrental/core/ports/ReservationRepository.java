package com.carrental.core.ports;

import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.enums.ReservationStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {
    Reservation save(Reservation reservation);
    Optional<Reservation> findById(Long id);
    Optional<Reservation> findByReservationNumber(String reservationNumber);
    List<Reservation> findAll();
    List<Reservation> findByCustomerId(Long customerId);
    List<Reservation> findByVehicleId(Long vehicleId);
    List<Reservation> findByStatus(ReservationStatus status);
    List<Reservation> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<Reservation> findActiveOnDate(LocalDate date);
    List<Reservation> searchByKeyword(String keyword);
    void deleteById(Long id);
    long countByStatus(ReservationStatus status);
    boolean hasConflict(Long vehicleId, LocalDate startDate, LocalDate endDate, Long excludeReservationId);

    /** Count of existing reservation_number values starting with the given prefix (e.g. "RES-202605-"). */
    long countByReservationNumberStartingWith(String prefix);
}
