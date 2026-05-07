package com.carrental.infrastructure.config;

import com.carrental.core.ports.*;
import com.carrental.core.security.PasswordEncoder;
import com.carrental.core.services.*;
import com.carrental.core.services.impl.*;
import com.carrental.infrastructure.security.BCryptPasswordEncoderAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoderAdapter();
    }

    @Bean
    public AuthService authService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return new AuthServiceImpl(userRepository, passwordEncoder);
    }

    @Bean
    public UserService userService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return new UserServiceImpl(userRepository, passwordEncoder);
    }

    @Bean
    public VehicleService vehicleService(VehicleRepository vehicleRepository) {
        return new VehicleServiceImpl(vehicleRepository);
    }

    @Bean
    public CustomerService customerService(CustomerRepository customerRepository) {
        return new CustomerServiceImpl(customerRepository);
    }

    @Bean
    public ReservationService reservationService(ReservationRepository reservationRepository,
                                                  VehicleRepository vehicleRepository) {
        return new ReservationServiceImpl(reservationRepository, vehicleRepository);
    }

    @Bean
    public InvoiceService invoiceService(InvoiceRepository invoiceRepository,
                                          ReservationRepository reservationRepository) {
        return new InvoiceServiceImpl(invoiceRepository, reservationRepository);
    }

    @Bean
    public MaintenanceService maintenanceService(MaintenanceRepository maintenanceRepository,
                                                  VehicleRepository vehicleRepository) {
        return new MaintenanceServiceImpl(maintenanceRepository, vehicleRepository);
    }
}
