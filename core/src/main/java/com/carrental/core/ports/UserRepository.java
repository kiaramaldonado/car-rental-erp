package com.carrental.core.ports;

import com.carrental.core.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    void deleteById(Long id);
    boolean existsByUsername(String username);
    long count();
}
