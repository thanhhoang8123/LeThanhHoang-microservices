package com.atl.customerservice.service;

import com.atl.customerservice.dto.request.CreateCustomerRequest;
import com.atl.customerservice.dto.request.UpdateCustomerRequest;
import com.atl.customerservice.dto.request.UpdateCustomerStatusRequest;
import com.atl.customerservice.dto.response.CustomerResponse;
import com.atl.customerservice.entity.CustomerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    CustomerResponse create(CreateCustomerRequest request);

    CustomerResponse getById(Long id);

    Page<CustomerResponse> search(String keyword, CustomerStatus status, Pageable pageable);

    CustomerResponse update(Long id, UpdateCustomerRequest request);

    CustomerResponse updateStatus(Long id, UpdateCustomerStatusRequest request);

    void deactivate(Long id);
}
