package com.atl.customerservice;

import com.atl.customerservice.dto.request.CreateCustomerAddressRequest;
import com.atl.customerservice.dto.request.CreateCustomerRequest;
import com.atl.customerservice.dto.response.CustomerAddressResponse;
import com.atl.customerservice.dto.response.CustomerResponse;
import com.atl.customerservice.entity.*;
import com.atl.customerservice.exception.ResourceNotFoundException;
import com.atl.customerservice.mapper.CustomerMapper;
import com.atl.customerservice.repository.CustomerAddressRepository;
import com.atl.customerservice.repository.CustomerRepository;
import com.atl.customerservice.service.impl.CustomerAddressServiceImpl;
import com.atl.customerservice.service.impl.CustomerServiceImpl;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceUnitTests {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerAddressRepository addressRepository;

    private CustomerServiceImpl customerService;
    private CustomerAddressServiceImpl addressService;
    private Validator validator;

    @BeforeEach
    void setUp() {
        CustomerMapper mapper = new CustomerMapper();
        customerService = new CustomerServiceImpl(customerRepository, mapper);
        addressService = new CustomerAddressServiceImpl(customerRepository, addressRepository, mapper);
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void createCustomer_valid_setsDefaultsAndCode() {
        CreateCustomerRequest req = new CreateCustomerRequest(
                null, "Nguyen Van An", null, "0901234567", "an@example.com", null
        );
        when(customerRepository.existsByCustomerCode(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CustomerResponse res = customerService.create(req);

        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.customerCode()).startsWith("CUS-");
        assertThat(res.customerType()).isEqualTo(CustomerType.INDIVIDUAL);
        assertThat(res.status()).isEqualTo(CustomerStatus.ACTIVE);
    }

    @Test
    void createCustomer_missingFullName_failsValidation() {
        CreateCustomerRequest req = new CreateCustomerRequest(
                CustomerType.INDIVIDUAL, "   ", null, "0901234567", null, null
        );

        var violations = validator.validate(req);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("fullName"));
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void deactivateCustomer_setsStatusInactiveWithoutDeleting() {
        Customer existing = new Customer();
        existing.setId(5L);
        existing.setStatus(CustomerStatus.ACTIVE);
        when(customerRepository.findById(5L)).thenReturn(Optional.of(existing));

        customerService.deactivate(5L);

        assertThat(existing.getStatus()).isEqualTo(CustomerStatus.INACTIVE);
        verify(customerRepository).save(existing);
        verify(customerRepository, never()).delete(any());
    }

    @Test
    void createDefaultAddress_clearsPreviousDefaultsFirst() {
        Customer owner = new Customer();
        owner.setId(2L);
        when(customerRepository.findById(2L)).thenReturn(Optional.of(owner));
        when(addressRepository.save(any(CustomerAddress.class))).thenAnswer(inv -> {
            CustomerAddress a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        CreateCustomerAddressRequest req = new CreateCustomerAddressRequest(
                "Le Thi B", "0912345678", "TP.HCM", "Quan 1", "Ben Nghe", "12 Le Loi", AddressType.PICKUP, true
        );

        CustomerAddressResponse res = addressService.create(2L, req);

        verify(addressRepository).resetDefaultFlag(2L);
        assertThat(res.isDefault()).isTrue();
        assertThat(res.isActive()).isTrue();
        assertThat(res.customerId()).isEqualTo(2L);
    }
}
