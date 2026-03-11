package com.shopeasy.userservice.repository;

import com.shopeasy.userservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    // ↑ Spring automatically generates SQL for these just from method names!
    // findByUsername → SELECT * FROM users WHERE username = ?
}
