package com.carrental.core.ports;

import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.domain.enums.VehicleStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    Vehicle save(Vehicle vehicle);
    Optional<Vehicle> findById(Long id);
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    List<Vehicle> findAll();
    List<Vehicle> findByStatus(VehicleStatus status);
    List<Vehicle> findByCategory(VehicleCategory category);
    List<Vehicle> findAvailableBetween(LocalDate startDate, LocalDate endDate);
    List<Vehicle> searchByKeyword(String keyword);
    void deleteById(Long id);
    long countByStatus(VehicleStatus status);
    boolean existsByLicensePlate(String licensePlate);
}
