/*
 * Copyright (c) 2026.
 * Project: Geolicense
 * Author: Alexsander Hendra Wijaya
 * Github: https://github.com/alexistdev
 * Email: alexistdev@gmail.com
 */

package com.alexistdev.geolicense.models.repository;

import com.alexistdev.geolicense.models.entity.License;
import com.alexistdev.geolicense.models.entity.LicenseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LicenseRepo extends JpaRepository<License, UUID> {

    @Query("SELECT l FROM License l WHERE l.isDeleted = false")
    Page<License> findByIsDeletedFalse(Pageable pageable);

    @Query(value = "SELECT * FROM glo_licenses p WHERE p.license_key = :licenseKey", nativeQuery = true)
    Optional<License> findByNameIncludingDeleted(String licenseKey);

    @Query("SELECT l FROM License l WHERE l.licenseKey = :licenseKey AND l.isDeleted = false")
    Optional<License> findByLicenseKeyAndIsDeletedFalse(String licenseKey);

    @Query("SELECT l FROM License l " +
            "JOIN FETCH l.user u " +
            "JOIN FETCH l.licensePlan lp " +
            "JOIN FETCH l.product p " +
            "WHERE u.id = :userId " +
            "AND l.isDeleted = false " +
            "AND u.isDeleted = false " +
            "AND lp.isDeleted = false " +
            "AND p.isDeleted = false")
    Page<License> findByUserIdAndIsDeletedFalse(Pageable pageable, UUID userId);

    @Query("SELECT l FROM License l " +
            "JOIN FETCH l.user u " +
            "JOIN FETCH l.licensePlan lp " +
            "JOIN FETCH l.product p " +
            "WHERE u.id = :userId " +
            "AND l.id = :licenseId " +
            "AND l.isDeleted = false " +
            "AND u.isDeleted = false " +
            "AND lp.isDeleted = false " +
            "AND p.isDeleted = false")
    Optional<License> findByLicenseIdAndUserIdAndIsDeletedFalse(UUID licenseId, UUID userId);

    long countByStatusAndIsDeletedFalse(LicenseStatus status);

    @Query("SELECT l FROM License l " +
            "JOIN FETCH l.user u " +
            "JOIN FETCH l.licensePlan lp " +
            "WHERE l.isDeleted = false " +
            "ORDER BY l.issuedAt DESC")
    List<License> findRecentLicenses(Pageable pageable);

}
