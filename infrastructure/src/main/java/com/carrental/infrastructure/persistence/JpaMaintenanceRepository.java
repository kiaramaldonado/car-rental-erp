package com.carrental.infrastructure.persistence;

import com.carrental.core.domain.MaintenanceRecord;
import com.carrental.core.domain.enums.MaintenanceType;
import com.carrental.core.ports.MaintenanceRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface JpaMaintenanceRepository extends JpaRepository<MaintenanceRecord, Long>, MaintenanceRepository {

    List<MaintenanceRecord> findByVehicleId(Long vehicleId);

    List<MaintenanceRecord> findByMaintenanceType(MaintenanceType type);

    @Query("SELECT m FROM MaintenanceRecord m WHERE m.maintenanceType = :type")
    List<MaintenanceRecord> findByType(@Param("type") MaintenanceType type);

    @Query("""
            SELECT m FROM MaintenanceRecord m
            WHERE m.serviceDate >= :start AND m.serviceDate <= :end
            """)
    List<MaintenanceRecord> findByDateRange(@Param("start") LocalDate start,
                                             @Param("end") LocalDate end);

    @Query("""
            SELECT m FROM MaintenanceRecord m
            WHERE m.completed = false
            AND (m.nextServiceDate < CURRENT_DATE
                 OR (m.nextServiceMileage IS NOT NULL AND m.vehicle.mileage >= m.nextServiceMileage))
            """)
    List<MaintenanceRecord> findOverdue();

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m WHERE m.vehicle.id = :vehicleId")
    BigDecimal sumCostByVehicleId(@Param("vehicleId") Long vehicleId);
}
