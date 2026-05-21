package com.carrental.core.services.impl;

import com.carrental.core.domain.Customer;
import com.carrental.core.ports.CustomerRepository;
import com.carrental.core.services.CustomerService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + customer.getEmail() + " already exists.");
        }
        if (customerRepository.existsByDriverLicense(customer.getDriverLicense())) {
            throw new IllegalArgumentException("Customer with driver license " + customer.getDriverLicense() + " already exists.");
        }
        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomer(Customer customer) {
        if (customer.getId() == null) {
            throw new IllegalArgumentException("Customer ID must not be null for update.");
        }
        customerRepository.findById(customer.getId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customer.getId()));
        return customerRepository.save(customer);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    @Override
    public Optional<Customer> findByDriverLicense(String driverLicense) {
        return customerRepository.findByDriverLicense(driverLicense);
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public List<Customer> searchByKeyword(String keyword) {
        return customerRepository.searchByKeyword(keyword);
    }

    @Override
    public void deleteCustomer(Long id) {
        customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
        customerRepository.deleteById(id);
    }

    @Override
    public void addLoyaltyPoints(Long customerId, int points) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + points);
        customerRepository.save(customer);
    }

    @Override
    public long count() {
        return customerRepository.count();
    }
}
