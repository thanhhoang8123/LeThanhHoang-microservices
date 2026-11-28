package com.atl.customerservice.service;

import com.atl.customerservice.dto.request.CreateCustomerAddressRequest;
import com.atl.customerservice.dto.request.UpdateCustomerAddressRequest;
import com.atl.customerservice.dto.response.CustomerAddressResponse;

import java.util.List;

public interface CustomerAddressService {

    CustomerAddressResponse create(Long customerId, CreateCustomerAddressRequest request);

    List<CustomerAddressResponse> getByCustomerId(Long customerId, boolean includeInactive);

    CustomerAddressResponse getById(Long id);

    CustomerAddressResponse update(Long id, UpdateCustomerAddressRequest request);

    void deactivate(Long id);
}
