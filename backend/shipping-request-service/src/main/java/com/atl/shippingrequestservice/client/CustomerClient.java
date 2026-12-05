package com.atl.shippingrequestservice.client;

import com.atl.shippingrequestservice.client.dto.CustomerLookupResponse;
import com.atl.shippingrequestservice.exception.BusinessException;
import com.atl.shippingrequestservice.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class CustomerClient {

    private final RestClient restClient;

    public CustomerClient(RestClient customerRestClient) {
        this.restClient = customerRestClient;
    }

    public CustomerLookupResponse getById(Long customerId) {
        try {
            CustomerLookupResponse customer = restClient.get()
                    .uri("/api/v1/customers/{id}", customerId)
                    .retrieve()
                    .body(CustomerLookupResponse.class);

            if (customer == null || customer.id() == null || customer.status() == null
                    || !customerId.equals(customer.id())) {
                throw new BusinessException(
                        "CUSTOMER_SERVICE_INVALID_RESPONSE",
                        "Customer Service trả về dữ liệu không hợp lệ",
                        HttpStatus.BAD_GATEWAY
                );
            }

            return customer;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException(
                    "CUSTOMER_NOT_FOUND",
                    "Không tìm thấy khách hàng: " + customerId
            );
        } catch (ResourceAccessException ex) {
            throw new BusinessException(
                    "CUSTOMER_SERVICE_UNAVAILABLE",
                    "Không thể kết nối Customer Service",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        } catch (RestClientResponseException ex) {
            throw new BusinessException(
                    "CUSTOMER_SERVICE_ERROR",
                    "Customer Service trả về lỗi",
                    HttpStatus.BAD_GATEWAY
            );
        } catch (RestClientException ex) {
            throw new BusinessException(
                    "CUSTOMER_SERVICE_INVALID_RESPONSE",
                    "Không thể đọc phản hồi từ Customer Service",
                    HttpStatus.BAD_GATEWAY
            );
        }
    }
}
