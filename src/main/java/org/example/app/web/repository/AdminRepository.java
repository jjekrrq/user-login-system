package org.example.app.web.repository;

import org.example.app.web.domain.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByAdminId(String adminId);
    boolean existsByAdminId(String adminId);
}
