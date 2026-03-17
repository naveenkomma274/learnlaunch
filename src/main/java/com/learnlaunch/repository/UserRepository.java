package com.learnlaunch.repository;

import com.learnlaunch.entity.Role;
import com.learnlaunch.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Auth — find by email for login
    Optional<User> findByEmail(String email);

    // Auth — check duplicate registration
    boolean existsByEmail(String email);

    // Admin — filter users by role
    List<User> findByRole(Role role);

    // Admin — search users by name
    List<User> findByFullNameContainingIgnoreCase(String name);
}