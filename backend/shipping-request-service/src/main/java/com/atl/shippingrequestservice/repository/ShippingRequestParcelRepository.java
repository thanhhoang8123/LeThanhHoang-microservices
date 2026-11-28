package com.atl.shippingrequestservice.repository;

import com.atl.shippingrequestservice.entity.ShippingRequestParcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShippingRequestParcelRepository extends JpaRepository<ShippingRequestParcel, Long> {

    List<ShippingRequestParcel> findByShippingRequestIdOrderByIdAsc(Long requestId);

    long countByShippingRequestId(Long requestId);
}
