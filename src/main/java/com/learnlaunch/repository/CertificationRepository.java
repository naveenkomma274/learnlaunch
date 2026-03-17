package com.learnlaunch.repository;

import com.learnlaunch.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, Long> {

    // All certifications for a user
    List<Certification> findByUserId(Long userId);

    // Platform-issued certs only (earned by completing courses)
    List<Certification> findByUserIdAndPlatformIssuedTrue(Long userId);

    // External certs only (uploaded by user)
    List<Certification> findByUserIdAndPlatformIssuedFalse(Long userId);

    // Check if platform cert already issued for this user+course combo
    Optional<Certification> findByUserIdAndCourseId(Long userId, Long courseId);

    // Find by credential ID (for verification)
    Optional<Certification> findByCredentialId(String credentialId);
}