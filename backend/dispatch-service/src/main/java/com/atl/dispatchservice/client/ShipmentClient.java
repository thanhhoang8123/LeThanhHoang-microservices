package com.atl.dispatchservice.client;

import com.atl.dispatchservice.exception.BusinessException;
import com.atl.dispatchservice.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ShipmentClient {
    private static final Logger log = LoggerFactory.getLogger(ShipmentClient.class);
    private final RestClient restClient;

    public ShipmentClient(RestClient shipmentRestClient) {
        this.restClient = shipmentRestClient;
    }

    public ShipmentLookupResponse getByTrackingNumber(String trackingNumber) {
        try {
            ShipmentLookupResponse response = restClient.get()
                    .uri("/api/v1/admin/shipments/by-tracking/{trackingNumber}", trackingNumber)
                    .retrieve()
                    .body(ShipmentLookupResponse.class);
            if (response == null || response.shipmentCode() == null) {
                throw new BusinessException(
                        "SHIPMENT_SERVICE_INVALID_RESPONSE",
                        "Phản hồi từ Shipment Service không hợp lệ",
                        HttpStatus.BAD_GATEWAY
                );
            }
            return response;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new ResourceNotFoundException("SHIPMENT_NOT_FOUND", "Không tìm thấy vận đơn: " + trackingNumber);
            }
            log.error("Shipment Service returned status {} for tracking {}", ex.getStatusCode().value(), trackingNumber);
            throw new BusinessException(
                    "SHIPMENT_SERVICE_ERROR",
                    "Shipment Service trả về lỗi khi kiểm tra vận đơn",
                    HttpStatus.BAD_GATEWAY
            );
        } catch (ResourceAccessException ex) {
            log.error("Cannot reach Shipment Service for tracking {}", trackingNumber, ex);
            throw new BusinessException(
                    "SHIPMENT_SERVICE_UNAVAILABLE",
                    "Không thể kết nối Shipment Service để xác minh vận đơn",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }
    }
}
