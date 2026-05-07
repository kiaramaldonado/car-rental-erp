package com.carrental.infrastructure.persistence;

import com.carrental.core.domain.Customer;
import com.carrental.core.ports.CustomerRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaCustomerRepository extends JpaRepository<Customer, Long>, CustomerRepository {

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByDriverLicense(String driverLicense);

    @Query("""
            SELECT c FROM Customer c
            WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.driverLicense) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Customer> searchByKeyword(@Param("keyword") String keyword);

    boolean existsByEmail(String email);

    boolean existsByDriverLicense(String driverLicense);
}
