package com.carrental.core.services;

import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.domain.enums.VehicleStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehicleService {
    Vehicle createVehicle(Vehicle vehicle);
    Vehicle updateVehicle(Vehicle vehicle);
    Optional<Vehicle> findById(Long id);
    List<Vehicle> findAll();
    List<Vehicle> findByStatus(VehicleStatus status);
    List<Vehicle> findByCategory(VehicleCategory category);
    List<Vehicle> findAvailableBetween(LocalDate startDate, LocalDate endDate);
    List<Vehicle> searchByKeyword(String keyword);
    void deleteVehicle(Long id);
    Vehicle updateStatus(Long vehicleId, VehicleStatus newStatus);
    void updateMileage(Long vehicleId, int newMileage);
    long countByStatus(VehicleStatus status);
}
