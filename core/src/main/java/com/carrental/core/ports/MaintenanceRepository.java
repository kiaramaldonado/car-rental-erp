package com.carrental.core.ports;

import com.carrental.core.domain.MaintenanceRecord;
import com.carrental.core.domain.enums.MaintenanceType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MaintenanceRepository {
    MaintenanceRecord save(MaintenanceRecord record);
    Optional<MaintenanceRecord> findById(Long id);
    List<MaintenanceRecord> findAll();
    List<MaintenanceRecord> findByVehicleId(Long vehicleId);
    List<MaintenanceRecord> findByType(MaintenanceType type);
    List<MaintenanceRecord> findByDateRange(LocalDate start, LocalDate end);
    List<MaintenanceRecord> findOverdue();
    void deleteById(Long id);
    BigDecimal sumCostByVehicleId(Long vehicleId);
}
