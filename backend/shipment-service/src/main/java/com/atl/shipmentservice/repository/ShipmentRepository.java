package com.atl.shipmentservice.repository;

import com.atl.shipmentservice.entity.Shipment;
import com.atl.shipmentservice.entity.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findBySourceRequestId(Long sourceRequestId);
    Optional<Shipment> findByShipmentCode(String shipmentCode);
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable);
}
