package com.carrental.infrastructure.persistence;

import com.carrental.core.domain.Vehicle;
import com.carrental.core.domain.enums.VehicleCategory;
import com.carrental.core.domain.enums.VehicleStatus;
import com.carrental.core.ports.VehicleRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaVehicleRepository extends JpaRepository<Vehicle, Long>, VehicleRepository {

    Optional<Vehicle> findByLicensePlate(String licensePlate);

    List<Vehicle> findByStatus(VehicleStatus status);

    List<Vehicle> findByCategory(VehicleCategory category);

    @Query("""
            SELECT v FROM Vehicle v
            WHERE v.status = 'AVAILABLE'
            AND v.id NOT IN (
                SELECT r.vehicle.id FROM Reservation r
                WHERE r.status NOT IN ('CANCELLED', 'COMPLETED')
                AND r.startDate < :endDate
                AND r.endDate > :startDate
            )
            """)
    List<Vehicle> findAvailableBetween(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT v FROM Vehicle v
            WHERE LOWER(v.make) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.model) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(v.color) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Vehicle> searchByKeyword(@Param("keyword") String keyword);

    long countByStatus(VehicleStatus status);

    boolean existsByLicensePlate(String licensePlate);
}
