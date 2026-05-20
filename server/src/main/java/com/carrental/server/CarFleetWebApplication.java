package com.carrental.server;

import com.carrental.infrastructure.CarRentalApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(
        basePackages = { "com.carrental.server", "com.carrental.infrastructure" },
        // Exclude the desktop app's @SpringBootApplication class — it would
        // re-trigger @EnableJpaRepositories and register duplicate beans.
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = CarRentalApplication.class)
)
@EntityScan(basePackages = "com.carrental.core.domain")
@EnableJpaRepositories(basePackages = "com.carrental.infrastructure.persistence")
public class CarFleetWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarFleetWebApplication.class, args);
    }
}
