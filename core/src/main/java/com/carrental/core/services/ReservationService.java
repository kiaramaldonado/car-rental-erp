package com.carrental.core.services;

import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.enums.ReservationStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationService {
    Reservation createReservation(Reservation reservation);
    Reservation updateReservation(Reservation reservation);
    Optional<Reservation> findById(Long id);
    Optional<Reservation> findByReservationNumber(String number);
    List<Reservation> findAll();
    List<Reservation> findByCustomerId(Long customerId);
    List<Reservation> findByVehicleId(Long vehicleId);
    List<Reservation> findByStatus(ReservationStatus status);
    List<Reservation> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<Reservation> searchByKeyword(String keyword);
    void cancelReservation(Long id);
    Reservation confirmReservation(Long id);
    Reservation activateReservation(Long id);
    Reservation completeReservation(Long id, int finalMileage);
    void deleteReservation(Long id);
    long countByStatus(ReservationStatus status);
}
