package com.atl.customerservice.controller;

import com.atl.customerservice.dto.request.CreateCustomerAddressRequest;
import com.atl.customerservice.dto.request.UpdateCustomerAddressRequest;
import com.atl.customerservice.dto.response.CustomerAddressResponse;
import com.atl.customerservice.service.CustomerAddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CustomerAddressController {

    private final CustomerAddressService addressService;

    public CustomerAddressController(CustomerAddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping("/customers/{customerId}/addresses")
    public ResponseEntity<CustomerAddressResponse> create(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateCustomerAddressRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.create(customerId, request));
    }

    @GetMapping("/customers/{customerId}/addresses")
    public ResponseEntity<List<CustomerAddressResponse>> getByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "false") boolean includeInactive
    ) {
        return ResponseEntity.ok(addressService.getByCustomerId(customerId, includeInactive));
    }

    @GetMapping("/addresses/{id}")
    public ResponseEntity<CustomerAddressResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(addressService.getById(id));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<CustomerAddressResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerAddressRequest request
    ) {
        return ResponseEntity.ok(addressService.update(id, request));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        addressService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
