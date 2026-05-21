package com.carrental.core.services;

import com.carrental.core.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerService {
    Customer createCustomer(Customer customer);
    Customer updateCustomer(Customer customer);
    Optional<Customer> findById(Long id);
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByDriverLicense(String driverLicense);
    List<Customer> findAll();
    List<Customer> searchByKeyword(String keyword);
    void deleteCustomer(Long id);
    void addLoyaltyPoints(Long customerId, int points);
    long count();
}
