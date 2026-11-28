package com.atl.customerservice.service.impl;

import com.atl.customerservice.dto.request.CreateCustomerRequest;
import com.atl.customerservice.dto.request.UpdateCustomerRequest;
import com.atl.customerservice.dto.request.UpdateCustomerStatusRequest;
import com.atl.customerservice.dto.response.CustomerResponse;
import com.atl.customerservice.entity.Customer;
import com.atl.customerservice.entity.CustomerStatus;
import com.atl.customerservice.entity.CustomerType;
import com.atl.customerservice.exception.ResourceNotFoundException;
import com.atl.customerservice.mapper.CustomerMapper;
import com.atl.customerservice.repository.CustomerRepository;
import com.atl.customerservice.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override
    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        Customer c = new Customer();
        c.setCustomerCode(generateCode());
        c.setCustomerType(req.customerType() != null ? req.customerType() : CustomerType.INDIVIDUAL);
        c.setFullName(req.fullName().trim());
        c.setBusinessName(normalize(req.businessName()));
        c.setPhone(req.phone().trim());
        c.setEmail(normalize(req.email()));
        c.setTaxCode(normalize(req.taxCode()));
        c.setStatus(CustomerStatus.ACTIVE);
        return customerMapper.toCustomerResponse(customerRepository.save(c));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return customerMapper.toCustomerResponse(loadById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> search(String keyword, CustomerStatus status, Pageable pageable) {
        return customerRepository.search(normalize(keyword), status, pageable)
                .map(customerMapper::toCustomerResponse);
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, UpdateCustomerRequest req) {
        Customer c = loadById(id);
        if (req.customerType() != null) {
            c.setCustomerType(req.customerType());
        }
        c.setFullName(req.fullName().trim());
        c.setBusinessName(normalize(req.businessName()));
        c.setPhone(req.phone().trim());
        c.setEmail(normalize(req.email()));
        c.setTaxCode(normalize(req.taxCode()));
        return customerMapper.toCustomerResponse(customerRepository.save(c));
    }

    @Override
    @Transactional
    public CustomerResponse updateStatus(Long id, UpdateCustomerStatusRequest req) {
        Customer c = loadById(id);
        c.setStatus(req.status());
        return customerMapper.toCustomerResponse(customerRepository.save(c));
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        Customer c = loadById(id);
        c.setStatus(CustomerStatus.INACTIVE);
        customerRepository.save(c);
    }

    private Customer loadById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CUSTOMER_NOT_FOUND", "Không tìm thấy khách hàng: " + id));
    }

    private String generateCode() {
        String code;
        do {
            int rand = ThreadLocalRandom.current().nextInt(100000, 999999);
            code = "CUS-" + Instant.now().getEpochSecond() + "-" + rand;
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }

    private static String normalize(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        return input.trim();
    }
}
