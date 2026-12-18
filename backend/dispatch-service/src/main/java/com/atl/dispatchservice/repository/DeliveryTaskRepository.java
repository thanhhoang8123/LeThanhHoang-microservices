package com.atl.dispatchservice.repository;

import com.atl.dispatchservice.entity.DeliveryTask;
import com.atl.dispatchservice.entity.DeliveryTaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryTaskRepository extends JpaRepository<DeliveryTask, Long> {
    Optional<DeliveryTask> findByShipmentCode(String shipmentCode);
    boolean existsByDriverId(Long driverId);
    long countByStatus(DeliveryTaskStatus status);
    Page<DeliveryTask> findByStatus(DeliveryTaskStatus status, Pageable pageable);
    Page<DeliveryTask> findByDriverId(Long driverId, Pageable pageable);
}
