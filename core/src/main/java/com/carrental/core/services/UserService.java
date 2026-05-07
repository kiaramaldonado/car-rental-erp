package com.carrental.core.services;

import com.carrental.core.domain.User;
import com.carrental.core.domain.enums.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User createUser(String username, String rawPassword, String fullName,
                    String email, UserRole role);
    User updateUser(User user);
    void changePassword(Long userId, String newRawPassword);
    void setActive(Long userId, boolean active);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    void deleteUser(Long id);
    long count();
}
