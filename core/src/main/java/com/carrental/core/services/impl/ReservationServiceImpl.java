package com.carrental.core.services.impl;

import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.ReservationStatus;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.ports.ReservationRepository;
import com.carrental.core.ports.VehicleRepository;
import com.carrental.core.services.ReservationService;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public Reservation createReservation(Reservation reservation) {
        validateReservationDates(reservation);
        boolean conflict = reservationRepository.hasConflict(
                reservation.getVehicle().getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                null
        );
        if (conflict) {
            throw new IllegalStateException("Vehicle is not available for the selected dates.");
        }
        reservation.setReservationNumber(generateReservationNumber());
        reservation.setDailyRate(reservation.getVehicle().getDailyRate());

        // ── Location-based surcharges ──────────────────────────────────────
        java.math.BigDecimal extras = reservation.getExtraCharges() != null
                ? reservation.getExtraCharges() : java.math.BigDecimal.ZERO;
        StringBuilder noteBuilder = new StringBuilder(
                reservation.getNotes() == null ? "" : reservation.getNotes());

        String vehicleLoc = reservation.getVehicle().getCurrentLocation();
        if (vehicleLoc != null
                && reservation.getPickupLocation() != null
                && !reservation.getPickupLocation().isBlank()
                && !vehicleLoc.equalsIgnoreCase(reservation.getPickupLocation())) {
            extras = extras.add(com.carrental.core.domain.Locations.RELOCATION_FEE);
            if (noteBuilder.length() > 0) noteBuilder.append(" · ");
            noteBuilder.append("Traslado del vehículo desde ")
                       .append(vehicleLoc).append(" a ")
                       .append(reservation.getPickupLocation())
                       .append(" (+").append(com.carrental.core.domain.Locations.RELOCATION_FEE).append(" €)");
        }
        if (reservation.getReturnLocation() != null
                && reservation.getPickupLocation() != null
                && !reservation.getReturnLocation().isBlank()
                && !reservation.getReturnLocation().equalsIgnoreCase(reservation.getPickupLocation())) {
            extras = extras.add(com.carrental.core.domain.Locations.ONE_WAY_FEE);
            if (noteBuilder.length() > 0) noteBuilder.append(" · ");
            noteBuilder.append("Devolución one-way en ")
                       .append(reservation.getReturnLocation())
                       .append(" (+").append(com.carrental.core.domain.Locations.ONE_WAY_FEE).append(" €)");
        }
        reservation.setExtraCharges(extras);
        if (noteBuilder.length() > 0) reservation.setNotes(noteBuilder.toString());

        reservation.setTotalAmount(reservation.calculateTotalAmount());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation updateReservation(Reservation reservation) {
        if (reservation.getId() == null) {
            throw new IllegalArgumentException("Reservation ID must not be null for update.");
        }
        validateReservationDates(reservation);
        if (reservation.getStartDate() != null) {
            boolean conflict = reservationRepository.hasConflict(
                    reservation.getVehicle().getId(),
                    reservation.getStartDate(),
                    reservation.getEndDate(),
                    reservation.getId()
            );
            if (conflict) {
                throw new IllegalStateException("Vehicle is not available for the selected dates.");
            }
        }
        reservation.setTotalAmount(reservation.calculateTotalAmount());
        return reservationRepository.save(reservation);
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    public Optional<Reservation> findByReservationNumber(String number) {
        return reservationRepository.findByReservationNumber(number);
    }

    @Override
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    public List<Reservation> findByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Reservation> findByVehicleId(Long vehicleId) {
        return reservationRepository.findByVehicleId(vehicleId);
    }

    @Override
    public List<Reservation> findByStatus(ReservationStatus status) {
        return reservationRepository.findByStatus(status);
    }

    @Override
    public List<Reservation> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return reservationRepository.findByDateRange(startDate, endDate);
    }

    @Override
    public List<Reservation> searchByKeyword(String keyword) {
        return reservationRepository.searchByKeyword(keyword);
    }

    @Override
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed reservation.");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        if (reservation.getVehicle().getStatus() == VehicleStatus.RESERVED) {
            vehicleRepository.save(reservation.getVehicle());
            reservation.getVehicle().setStatus(VehicleStatus.AVAILABLE);
        }
        reservationRepository.save(reservation);
    }

    @Override
    public Reservation confirmReservation(Long id) {
        Reservation reservation = getReservationInStatus(id, ReservationStatus.PENDING);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.getVehicle().setStatus(VehicleStatus.RESERVED);
        vehicleRepository.save(reservation.getVehicle());
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation activateReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));
        if (reservation.getStatus() != ReservationStatus.CONFIRMED && reservation.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Reservation must be PENDING or CONFIRMED to activate.");
        }
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.getVehicle().setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(reservation.getVehicle());
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation completeReservation(Long id, int finalMileage) {
        Reservation reservation = getReservationInStatus(id, ReservationStatus.ACTIVE);
        reservation.setStatus(ReservationStatus.COMPLETED);
        Vehicle vehicle = reservation.getVehicle();
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        if (finalMileage > vehicle.getMileage()) {
            vehicle.setMileage(finalMileage);
        }
        // The vehicle now lives at the customer's return location until the next rental.
        if (reservation.getReturnLocation() != null && !reservation.getReturnLocation().isBlank()) {
            vehicle.setCurrentLocation(reservation.getReturnLocation());
        }
        vehicleRepository.save(vehicle);
        return reservationRepository.save(reservation);
    }

    @Override
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));
        if (reservation.getStatus() == ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Cannot delete an active reservation.");
        }
        reservationRepository.deleteById(id);
    }

    @Override
    public long countByStatus(ReservationStatus status) {
        return reservationRepository.countByStatus(status);
    }

    private Reservation getReservationInStatus(Long id, ReservationStatus expectedStatus) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));
        if (reservation.getStatus() != expectedStatus) {
            throw new IllegalStateException("Reservation must be " + expectedStatus + " but is " + reservation.getStatus());
        }
        return reservation;
    }

    private void validateReservationDates(Reservation reservation) {
        if (reservation.getStartDate() != null && reservation.getEndDate() != null
                && !reservation.getStartDate().isBefore(reservation.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before end date.");
        }
    }

    /**
     * Builds the next sequential number from the DB to avoid in-memory counter
     * bugs (would reset to 0 on every restart). Format: RES-YYYYMM-NNNN.
     */
    private String generateReservationNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String prefix = "RES-" + date + "-";
        long next = reservationRepository.countByReservationNumberStartingWith(prefix) + 1;
        return prefix + String.format("%04d", next);
    }
}
