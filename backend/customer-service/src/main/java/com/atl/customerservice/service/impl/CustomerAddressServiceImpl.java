package com.atl.customerservice.service.impl;

import com.atl.customerservice.dto.request.*;
import com.atl.customerservice.dto.response.CustomerAddressResponse;
import com.atl.customerservice.entity.CustomerAddress;
import com.atl.customerservice.exception.ResourceNotFoundException;
import com.atl.customerservice.mapper.CustomerMapper;
import com.atl.customerservice.repository.*;
import com.atl.customerservice.service.CustomerAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerAddressServiceImpl implements CustomerAddressService {

    private final CustomerRepository customers;
    private final CustomerAddressRepository addresses;
    private final CustomerMapper mapper;

    public CustomerAddressServiceImpl(CustomerRepository customers, CustomerAddressRepository addresses, CustomerMapper mapper) {
        this.customers = customers;
        this.addresses = addresses;
        this.mapper = mapper;
    }

    @Override
    public CustomerAddressResponse create(Long customerId, CreateCustomerAddressRequest req) {
        var owner = customers.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("CUSTOMER_NOT_FOUND", "Không tìm thấy khách hàng: " + customerId));
        boolean makeDefault = Boolean.TRUE.equals(req.isDefault());
        if (makeDefault) {
            addresses.resetDefaultFlag(customerId);
        }
        return mapper.toAddressResponse(addresses.save(mapper.toNewAddress(owner, req, makeDefault)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddressResponse> getByCustomerId(Long customerId, boolean includeInactive) {
        if (!customers.existsById(customerId)) {
            throw new ResourceNotFoundException("CUSTOMER_NOT_FOUND", "Không tìm thấy khách hàng: " + customerId);
        }
        var rows = includeInactive ? addresses.findAllByCustomer(customerId) : addresses.findActiveByCustomer(customerId);
        return rows.stream().map(mapper::toAddressResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerAddressResponse getById(Long id) {
        return mapper.toAddressResponse(requireById(id));
    }

    @Override
    public CustomerAddressResponse update(Long id, UpdateCustomerAddressRequest req) {
        CustomerAddress row = requireById(id);
        if (Boolean.TRUE.equals(req.isDefault())) {
            addresses.resetDefaultFlag(row.getCustomer().getId());
            row.setDefault(true);
        } else if (Boolean.FALSE.equals(req.isDefault())) {
            row.setDefault(false);
        }
        mapper.copyAddressUpdate(row, req);
        return mapper.toAddressResponse(addresses.save(row));
    }

    @Override
    public void deactivate(Long id) {
        CustomerAddress row = requireById(id);
        row.setActive(false);
        row.setDefault(false);
        addresses.save(row);
    }

    private CustomerAddress requireById(Long id) {
        return addresses.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ADDRESS_NOT_FOUND", "Không tìm thấy địa chỉ: " + id));
    }
}
