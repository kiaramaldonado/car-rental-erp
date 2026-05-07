package com.carrental.core.ports;

import com.carrental.core.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(Long id);
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByDriverLicense(String driverLicense);
    List<Customer> findAll();
    List<Customer> searchByKeyword(String keyword);
    void deleteById(Long id);
    long count();
    boolean existsByEmail(String email);
    boolean existsByDriverLicense(String driverLicense);
}
