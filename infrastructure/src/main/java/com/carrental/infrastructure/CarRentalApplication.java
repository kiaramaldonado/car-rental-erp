package com.carrental.infrastructure;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.carrental")
@EntityScan(basePackages = "com.carrental.core.domain")
@EnableJpaRepositories(basePackages = "com.carrental.infrastructure.persistence")
public class CarRentalApplication {
    // Entry point is in the presentation module (Launcher)
}
