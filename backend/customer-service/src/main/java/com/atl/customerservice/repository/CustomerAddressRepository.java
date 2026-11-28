package com.atl.customerservice.repository;

import com.atl.customerservice.entity.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {

    @Query("SELECT a FROM CustomerAddress a WHERE a.customer.id = :cid AND a.isActive = true ORDER BY a.isDefault DESC, a.createdAt DESC")
    List<CustomerAddress> findActiveByCustomer(@Param("cid") Long customerId);

    @Query("SELECT a FROM CustomerAddress a WHERE a.customer.id = :cid ORDER BY a.isDefault DESC, a.createdAt DESC")
    List<CustomerAddress> findAllByCustomer(@Param("cid") Long customerId);

    @Modifying
    @Query("UPDATE CustomerAddress a SET a.isDefault = false WHERE a.customer.id = :cid AND a.isDefault = true")
    int resetDefaultFlag(@Param("cid") Long customerId);
}
