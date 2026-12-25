package com.alexistdev.geolicense.models.repository;

import com.alexistdev.geolicense.models.entity.Role;
import com.alexistdev.geolicense.models.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepo extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.id = :id AND u.role != Role.ADMIN AND u.isSuspended = false")
    Optional<User> findByIdByRoleNotAdminNotSuspended(@Param("id") UUID id);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.role != Role.ADMIN AND u.isSuspended = false")
    Optional<User> findByEmailByRoleNotAdminNotSuspended(@Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.role != :role")
    Page<User> findByRoleNot(@Param("role") Role role, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role != :role")
    long countByRoleNot(@Param("role") Role role);

    @Query("SELECT u FROM User u WHERE (LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND u.role != com.alexistdev.geolicense.models.entity.Role.ADMIN")
    Page<User> findByFilter(@Param("keyword") String keyword, Pageable pageable);

}
