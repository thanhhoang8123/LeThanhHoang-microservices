package com.atl.shippingrequestservice;

import com.atl.shippingrequestservice.client.CustomerClient;
import com.atl.shippingrequestservice.client.dto.CustomerLookupResponse;
import com.atl.shippingrequestservice.exception.BusinessException;
import com.atl.shippingrequestservice.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CustomerClientTests {

    private static final String CUSTOMER_SERVICE_URL = "http://customer-service";

    private MockRestServiceServer mockServer;
    private CustomerClient customerClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(CUSTOMER_SERVICE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        customerClient = new CustomerClient(builder.build());
    }

    @Test
    void getById_returnsCustomerStatus() {
        mockServer.expect(requestTo(CUSTOMER_SERVICE_URL + "/api/v1/customers/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"id\":7,\"status\":\"ACTIVE\",\"fullName\":\"Sender\"}",
                        MediaType.APPLICATION_JSON
                ));

        CustomerLookupResponse customer = customerClient.getById(7L);

        assertThat(customer.id()).isEqualTo(7L);
        assertThat(customer.status()).isEqualTo(CustomerLookupResponse.Status.ACTIVE);
        mockServer.verify();
    }

    @Test
    void getById_mapsRemoteNotFoundToCustomerNotFound() {
        mockServer.expect(requestTo(CUSTOMER_SERVICE_URL + "/api/v1/customers/404"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> customerClient.getById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("404");

        mockServer.verify();
    }

    @Test
    void getById_mapsConnectionFailureToServiceUnavailable() {
        mockServer.expect(requestTo(CUSTOMER_SERVICE_URL + "/api/v1/customers/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withException(new IOException("connection refused")));

        assertThatThrownBy(() -> customerClient.getById(7L))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> assertThat(((BusinessException) exception).getStatus())
                        .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE));

        mockServer.verify();
    }

    @Test
    void getById_mapsRemoteServerErrorToBadGateway() {
        mockServer.expect(requestTo(CUSTOMER_SERVICE_URL + "/api/v1/customers/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> customerClient.getById(7L))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> assertThat(((BusinessException) exception).getStatus())
                        .isEqualTo(HttpStatus.BAD_GATEWAY));

        mockServer.verify();
    }

    @Test
    void getById_rejectsResponseForDifferentCustomer() {
        mockServer.expect(requestTo(CUSTOMER_SERVICE_URL + "/api/v1/customers/7"))
                .andRespond(withSuccess(
                        "{\"id\":8,\"status\":\"ACTIVE\"}",
                        MediaType.APPLICATION_JSON
                ));

        assertThatThrownBy(() -> customerClient.getById(7L))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> assertThat(((BusinessException) exception).getStatus())
                        .isEqualTo(HttpStatus.BAD_GATEWAY));

        mockServer.verify();
    }
}
