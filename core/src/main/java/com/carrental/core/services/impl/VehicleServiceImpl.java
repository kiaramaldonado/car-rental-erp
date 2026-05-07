package com.carrental.core.services.impl;

import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.ports.VehicleRepository;
import com.carrental.core.services.VehicleService;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Override
    public Vehicle createVehicle(Vehicle vehicle) {
        if (vehicleRepository.existsByLicensePlate(vehicle.getLicensePlate())) {
            throw new IllegalArgumentException("Vehicle with license plate " + vehicle.getLicensePlate() + " already exists.");
        }
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        return vehicleRepository.save(vehicle);
    }

    @Override
    public Vehicle updateVehicle(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            throw new IllegalArgumentException("Vehicle ID must not be null for update.");
        }
        vehicleRepository.findById(vehicle.getId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicle.getId()));
        return vehicleRepository.save(vehicle);
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    @Override
    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    @Override
    public List<Vehicle> findByStatus(VehicleStatus status) {
        return vehicleRepository.findByStatus(status);
    }

    @Override
    public List<Vehicle> findByCategory(VehicleCategory category) {
        return vehicleRepository.findByCategory(category);
    }

    @Override
    public List<Vehicle> findAvailableBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date.");
        }
        return vehicleRepository.findAvailableBetween(startDate, endDate);
    }

    @Override
    public List<Vehicle> searchByKeyword(String keyword) {
        return vehicleRepository.searchByKeyword(keyword);
    }

    @Override
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + id));
        if (vehicle.getStatus() == VehicleStatus.RENTED || vehicle.getStatus() == VehicleStatus.RESERVED) {
            throw new IllegalStateException("Cannot delete a vehicle that is currently rented or reserved.");
        }
        vehicleRepository.deleteById(id);
    }

    @Override
    public Vehicle updateStatus(Long vehicleId, VehicleStatus newStatus) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));
        vehicle.setStatus(newStatus);
        return vehicleRepository.save(vehicle);
    }

    @Override
    public void updateMileage(Long vehicleId, int newMileage) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));
        if (newMileage < vehicle.getMileage()) {
            throw new IllegalArgumentException("New mileage cannot be less than current mileage.");
        }
        vehicle.setMileage(newMileage);
        vehicleRepository.save(vehicle);
    }

    @Override
    public long countByStatus(VehicleStatus status) {
        return vehicleRepository.countByStatus(status);
    }
}
