package com.atl.shippingrequestservice.repository;

import com.atl.shippingrequestservice.entity.ShippingRequest;
import com.atl.shippingrequestservice.entity.ShippingRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShippingRequestRepository extends JpaRepository<ShippingRequest, Long> {

    boolean existsByRequestCode(String requestCode);

    @Query("""
            SELECT r FROM ShippingRequest r
            WHERE (:customerId IS NULL OR r.customerId = :customerId)
              AND (:status IS NULL OR r.status = :status)
            """)
    Page<ShippingRequest> search(
            @Param("customerId") Long customerId,
            @Param("status") ShippingRequestStatus status,
            Pageable pageable
    );
}
