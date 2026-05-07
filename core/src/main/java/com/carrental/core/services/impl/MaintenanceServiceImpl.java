package com.carrental.core.services.impl;

import com.carrental.core.domain.MaintenanceRecord;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.ports.MaintenanceRepository;
import com.carrental.core.ports.VehicleRepository;
import com.carrental.core.services.MaintenanceService;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public MaintenanceRecord scheduleService(MaintenanceRecord record) {
        if (record.getVehicle() == null) {
            throw new IllegalArgumentException("Vehicle must be specified.");
        }
        if (!record.getCompleted()) {
            record.getVehicle().setStatus(VehicleStatus.IN_MAINTENANCE);
            vehicleRepository.save(record.getVehicle());
        }
        return maintenanceRepository.save(record);
    }

    @Override
    public MaintenanceRecord updateRecord(MaintenanceRecord record) {
        if (record.getId() == null) {
            throw new IllegalArgumentException("Record ID must not be null for update.");
        }
        MaintenanceRecord existing = maintenanceRepository.findById(record.getId())
                .orElseThrow(() -> new IllegalArgumentException("Maintenance record not found: " + record.getId()));

        if (!existing.getCompleted() && record.getCompleted()) {
            record.getVehicle().setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(record.getVehicle());
        }
        return maintenanceRepository.save(record);
    }

    @Override
    public Optional<MaintenanceRecord> findById(Long id) {
        return maintenanceRepository.findById(id);
    }

    @Override
    public List<MaintenanceRecord> findAll() {
        return maintenanceRepository.findAll();
    }

    @Override
    public List<MaintenanceRecord> findByVehicleId(Long vehicleId) {
        return maintenanceRepository.findByVehicleId(vehicleId);
    }

    @Override
    public List<MaintenanceRecord> findOverdue() {
        return maintenanceRepository.findOverdue();
    }

    @Override
    public void deleteRecord(Long id) {
        maintenanceRepository.deleteById(id);
    }

    @Override
    public BigDecimal getTotalCostForVehicle(Long vehicleId) {
        BigDecimal result = maintenanceRepository.sumCostByVehicleId(vehicleId);
        return result != null ? result : BigDecimal.ZERO;
    }
}
