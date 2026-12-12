package com.atl.shippingrequestservice;

import com.atl.shippingrequestservice.client.CustomerClient;
import com.atl.shippingrequestservice.client.dto.CustomerLookupResponse;
import com.atl.shippingrequestservice.dto.request.CreateShippingRequestDto;
import com.atl.shippingrequestservice.dto.request.ParcelLineRequest;
import com.atl.shippingrequestservice.dto.request.RejectShippingRequestDto;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.entity.ShippingRequest;
import com.atl.shippingrequestservice.entity.ShippingRequestStatus;
import com.atl.shippingrequestservice.exception.BusinessException;
import com.atl.shippingrequestservice.exception.ResourceNotFoundException;
import com.atl.shippingrequestservice.mapper.ShippingRequestMapper;
import com.atl.shippingrequestservice.messaging.outbox.ShippingRequestOutboxService;
import com.atl.shippingrequestservice.repository.ShippingRequestParcelRepository;
import com.atl.shippingrequestservice.repository.ShippingRequestRepository;
import com.atl.shippingrequestservice.service.impl.ShippingRequestServiceImpl;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShippingRequestServiceUnitTests {

    @Mock
    private ShippingRequestRepository requestRepository;

    @Mock
    private ShippingRequestParcelRepository parcelRepository;

    @Mock
    private CustomerClient customerClient;

    private ShippingRequestServiceImpl service;
    private Validator validator;

    @BeforeEach
    void setUp() {
        service = new ShippingRequestServiceImpl(
                requestRepository,
                parcelRepository,
                new ShippingRequestMapper(),
                customerClient,
                org.mockito.Mockito.mock(ShippingRequestOutboxService.class)
        );
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void createRequest_valid_defaultsToSubmittedWithParcels() {
        CreateShippingRequestDto dto = validRequest(1L);

        when(customerClient.getById(1L)).thenReturn(activeCustomer(1L));
        when(requestRepository.existsByRequestCode(anyString())).thenReturn(false);
        when(requestRepository.save(any(ShippingRequest.class))).thenAnswer(inv -> {
            ShippingRequest r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        ShippingRequestResponse res = service.create(dto);

        assertThat(res.id()).isEqualTo(100L);
        assertThat(res.requestCode()).startsWith("SR-");
        assertThat(res.status()).isEqualTo(ShippingRequestStatus.SUBMITTED);
        assertThat(res.parcels()).hasSize(1);
        verify(customerClient).getById(1L);
    }

    @Test
    void createRequest_inactiveSenderDoesNotPersistRequest() {
        when(customerClient.getById(1L)).thenReturn(new CustomerLookupResponse(
                1L,
                CustomerLookupResponse.Status.INACTIVE
        ));

        assertThatThrownBy(() -> service.create(validRequest(1L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("đang hoạt động");

        verify(requestRepository, never()).save(any(ShippingRequest.class));
        verify(requestRepository, never()).existsByRequestCode(anyString());
    }

    @Test
    void createRequest_missingSenderDoesNotPersistRequest() {
        when(customerClient.getById(404L)).thenThrow(
                new ResourceNotFoundException("CUSTOMER_NOT_FOUND", "Không tìm thấy khách hàng: 404")
        );

        assertThatThrownBy(() -> service.create(validRequest(404L)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(requestRepository, never()).save(any(ShippingRequest.class));
        verify(requestRepository, never()).existsByRequestCode(anyString());
    }

    @Test
    void createRequest_customerServiceUnavailableDoesNotPersistRequest() {
        when(customerClient.getById(1L)).thenThrow(new BusinessException(
                "CUSTOMER_SERVICE_UNAVAILABLE",
                "Không thể kết nối Customer Service",
                HttpStatus.SERVICE_UNAVAILABLE
        ));

        assertThatThrownBy(() -> service.create(validRequest(1L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Customer Service");

        verify(requestRepository, never()).save(any(ShippingRequest.class));
        verify(requestRepository, never()).existsByRequestCode(anyString());
    }

    @Test
    void createRequest_negativeCodOrMissingReceiver_failsValidation() {
        CreateShippingRequestDto dto = new CreateShippingRequestDto(
                1L,
                "Nguyen Van A", "0901111111", "123 Nguyen Trai",
                "Tran Thi B", "", "",
                null,
                BigDecimal.ZERO, new BigDecimal("-100"), BigDecimal.ZERO,
                false,
                List.of(new ParcelLineRequest("Hop giay", 1, 500, null, null, null))
        );

        var violations = validator.validate(dto);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("codAmount"));
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("receiverPhone"));
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("receiverAddress"));
    }

    @Test
    void submit_whenAlreadySubmitted_throwsConflict() {
        ShippingRequest existing = new ShippingRequest();
        existing.setId(10L);
        existing.setStatus(ShippingRequestStatus.SUBMITTED);
        when(requestRepository.findById(10L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.submit(10L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("DRAFT");
    }

    @Test
    void reject_withoutReason_failsValidation() {
        var violations = validator.validate(new RejectShippingRequestDto("   "));
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("rejectionReason"));
    }

    @Test
    void cancel_whenAlreadyConverted_throwsConflict() {
        ShippingRequest existing = new ShippingRequest();
        existing.setId(12L);
        existing.setStatus(ShippingRequestStatus.ACCEPTED);
        existing.setShipmentId("SHP-001");
        when(requestRepository.findById(12L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.cancel(12L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("SHP-001");
    }

    private CreateShippingRequestDto validRequest(Long customerId) {
        return new CreateShippingRequestDto(
                customerId,
                "Nguyen Van A", "0901111111", "123 Nguyen Trai, TP.HCM",
                "Tran Thi B", "0902222222", "456 Le Duan, Ha Noi",
                "Giao gio hanh chinh",
                new BigDecimal("1000000"), new BigDecimal("500000"), new BigDecimal("35000"),
                false,
                List.of(new ParcelLineRequest("Thung quan ao", 2, 1500, new BigDecimal("30"), new BigDecimal("20"), new BigDecimal("15")))
        );
    }

    private CustomerLookupResponse activeCustomer(Long customerId) {
        return new CustomerLookupResponse(customerId, CustomerLookupResponse.Status.ACTIVE);
    }
}
