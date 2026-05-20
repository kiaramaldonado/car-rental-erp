package com.carrental.core.domain;

import com.carrental.core.domain.enums.MaintenanceType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false, length = 30)
    private MaintenanceType maintenanceType;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;

    @Column(name = "mileage_at_service", nullable = false)
    private Integer mileageAtService;

    @Column(name = "next_service_mileage")
    private Integer nextServiceMileage;

    @Column(name = "next_service_date")
    private LocalDate nextServiceDate;

    @Column(name = "technician_name", length = 100)
    private String technicianName;

    @Column(name = "workshop_name", length = 100)
    private String workshopName;

    @Column(name = "is_completed", nullable = false)
    @Builder.Default
    private Boolean completed = true;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public boolean isDueForService() {
        if (nextServiceDate != null && nextServiceDate.isBefore(LocalDate.now())) {
            return true;
        }
        if (nextServiceMileage != null && vehicle != null) {
            return vehicle.getMileage() >= nextServiceMileage;
        }
        return false;
    }
}
