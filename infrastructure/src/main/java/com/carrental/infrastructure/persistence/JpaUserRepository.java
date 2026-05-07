package com.carrental.infrastructure.persistence;

import com.carrental.core.domain.User;
import com.carrental.core.ports.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
