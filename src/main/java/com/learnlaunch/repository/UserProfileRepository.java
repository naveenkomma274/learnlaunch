package com.learnlaunch.repository;

import com.learnlaunch.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    // Fetch profile by the associated user's ID
    Optional<UserProfile> findByUserId(Long userId);

    // Check if profile already exists for a user
    boolean existsByUserId(Long userId);
}