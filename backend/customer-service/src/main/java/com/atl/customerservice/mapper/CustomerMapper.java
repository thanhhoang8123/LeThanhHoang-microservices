package com.atl.customerservice.mapper;

import com.atl.customerservice.dto.request.CreateCustomerAddressRequest;
import com.atl.customerservice.dto.request.UpdateCustomerAddressRequest;
import com.atl.customerservice.dto.response.CustomerAddressResponse;
import com.atl.customerservice.dto.response.CustomerResponse;
import com.atl.customerservice.entity.AddressType;
import com.atl.customerservice.entity.Customer;
import com.atl.customerservice.entity.CustomerAddress;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getCustomerCode(),
                customer.getCustomerType(),
                customer.getFullName(),
                customer.getBusinessName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getTaxCode(),
                customer.getStatus(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    public CustomerAddressResponse toAddressResponse(CustomerAddress address) {
        return new CustomerAddressResponse(
                address.getId(),
                address.getCustomer().getId(),
                address.getRecipientName(),
                address.getPhone(),
                address.getProvince(),
                address.getDistrict(),
                address.getWard(),
                address.getAddressLine(),
                address.getAddressType(),
                address.isDefault(),
                address.isActive(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }

    public CustomerAddress toNewAddress(Customer owner, CreateCustomerAddressRequest req, boolean markDefault) {
        CustomerAddress entity = new CustomerAddress();
        entity.setCustomer(owner);
        entity.setRecipientName(req.recipientName().trim());
        entity.setPhone(req.phone().trim());
        entity.setProvince(req.province().trim());
        entity.setDistrict(clean(req.district()));
        entity.setWard(clean(req.ward()));
        entity.setAddressLine(req.addressLine().trim());
        entity.setAddressType(req.addressType() != null ? req.addressType() : AddressType.PICKUP);
        entity.setDefault(markDefault);
        entity.setActive(true);
        return entity;
    }

    public void copyAddressUpdate(CustomerAddress entity, UpdateCustomerAddressRequest req) {
        entity.setRecipientName(req.recipientName().trim());
        entity.setPhone(req.phone().trim());
        entity.setProvince(req.province().trim());
        entity.setDistrict(clean(req.district()));
        entity.setWard(clean(req.ward()));
        entity.setAddressLine(req.addressLine().trim());
        if (req.addressType() != null) {
            entity.setAddressType(req.addressType());
        }
    }

    private String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
