package com.carrental.core.services;

import com.carrental.core.domain.MaintenanceRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MaintenanceService {
    MaintenanceRecord scheduleService(MaintenanceRecord record);
    MaintenanceRecord updateRecord(MaintenanceRecord record);
    Optional<MaintenanceRecord> findById(Long id);
    List<MaintenanceRecord> findAll();
    List<MaintenanceRecord> findByVehicleId(Long vehicleId);
    List<MaintenanceRecord> findOverdue();
    void deleteRecord(Long id);
    BigDecimal getTotalCostForVehicle(Long vehicleId);
}
