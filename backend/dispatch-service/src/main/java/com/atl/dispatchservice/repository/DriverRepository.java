package com.atl.dispatchservice.repository;

import com.atl.dispatchservice.entity.Driver;
import com.atl.dispatchservice.entity.DriverStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    boolean existsByDriverCode(String driverCode);
    boolean existsByPhone(String phone);
    boolean existsByPhoneAndIdNot(String phone, Long id);
    long countByStatus(DriverStatus status);
    Page<Driver> findByStatus(DriverStatus status, Pageable pageable);
}
