package com.atl.shipmentservice.service;

import com.atl.contract.shipping.DeliveryStatusUpdatedEvent;
import com.atl.contract.shipping.ShipmentCreatedEvent;
import com.atl.contract.shipping.ShippingRequestAcceptedEvent;
import com.atl.shipmentservice.dto.ShipmentResponse;
import com.atl.shipmentservice.entity.Shipment;
import com.atl.shipmentservice.entity.ShipmentStatus;
import com.atl.shipmentservice.repository.ShipmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ShipmentService {
    private static final Logger log = LoggerFactory.getLogger(ShipmentService.class);
    private final ShipmentRepository repository;

    public ShipmentService(ShipmentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ShipmentCreatedEvent createFromAcceptedRequest(ShippingRequestAcceptedEvent event) {
        validate(event);
        Shipment shipment = repository.findBySourceRequestId(event.requestId()).orElseGet(() -> {
            Shipment created = new Shipment();
            created.setShipmentCode("SHP-" + event.requestId());
            created.setTrackingNumber("ATL" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
            created.setSourceRequestId(event.requestId());
            created.setSourceRequestCode(event.requestCode());
            created.setCustomerId(event.customerId());
            created.setSenderName(event.senderName());
            created.setSenderPhone(event.senderPhone());
            created.setSenderAddress(event.senderAddress());
            created.setReceiverName(event.receiverName());
            created.setReceiverPhone(event.receiverPhone());
            created.setReceiverAddress(event.receiverAddress());
            created.setDeclaredValue(event.declaredValue());
            created.setCodAmount(event.codAmount());
            created.setShippingFee(event.estimatedFee());
            event.parcels().forEach(parcel -> created.addParcel(new com.atl.shipmentservice.entity.ShipmentParcel(
                    parcel.description(), nextTrackingCode(), parcel.quantity(), parcel.weightGram(),
                    parcel.lengthCm(), parcel.widthCm(), parcel.heightCm())));
            return repository.save(created);
        });
        return new ShipmentCreatedEvent(UUID.randomUUID(), event.requestId(), shipment.getShipmentCode(),
                shipment.getTrackingNumber(), shipment.getCreatedAt() == null ? java.time.Instant.now() : shipment.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public Page<ShipmentResponse> search(ShipmentStatus status, Pageable pageable) {
        Page<Shipment> page = status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getById(Long id) {
        Shipment shipment = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment not found"));
        return toResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getBySourceRequestId(Long requestId) {
        Shipment shipment = repository.findBySourceRequestId(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment not found for source request"));
        return toResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getByTrackingNumber(String trackingNumber) {
        Shipment shipment = repository.findByTrackingNumber(trackingNumber.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment not found for tracking number"));
        return toResponse(shipment);
    }

    @Transactional
    public ShipmentResponse updateStatus(Long id, ShipmentStatus newStatus) {
        Shipment shipment = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment not found"));
        if (shipment.getStatus() == ShipmentStatus.DELIVERED || shipment.getStatus() == ShipmentStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Không thể thay đổi trạng thái vận đơn đã hoàn tất hoặc đã hủy (" + shipment.getStatus() + ")"
            );
        }
        shipment.setStatus(newStatus);
        return toResponse(repository.save(shipment));
    }

    @Transactional
    public void applyDeliveryUpdate(DeliveryStatusUpdatedEvent event) {
        if (event == null || blank(event.shipmentCode()) || blank(event.taskStatus())) {
            throw new IllegalArgumentException("Invalid delivery.status-updated event");
        }
        Shipment shipment = repository.findByShipmentCode(event.shipmentCode())
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + event.shipmentCode()));
        if (shipment.getStatus() == ShipmentStatus.DELIVERED || shipment.getStatus() == ShipmentStatus.CANCELLED) {
            log.info("Ignoring delivery update for terminal shipment {} (status={})",
                    shipment.getShipmentCode(), shipment.getStatus());
            return;
        }
        ShipmentStatus mapped = switch (event.taskStatus()) {
            case "ASSIGNED" -> ShipmentStatus.PICKUP_SCHEDULED;
            case "PICKED_UP" -> ShipmentStatus.PICKED_UP;
            case "OUT_FOR_DELIVERY" -> ShipmentStatus.OUT_FOR_DELIVERY;
            case "DELIVERED" -> ShipmentStatus.DELIVERED;
            case "FAILED_DELIVERY" -> ShipmentStatus.FAILED_DELIVERY;
            default -> null;
        };
        if (mapped == null || mapped == shipment.getStatus()) {
            return;
        }
        shipment.setStatus(mapped);
        repository.save(shipment);
        log.info("Synced shipment {} status -> {} from Dispatch event", shipment.getShipmentCode(), mapped);
    }

    private void validate(ShippingRequestAcceptedEvent event) {
        if (event == null || event.eventId() == null || event.requestId() == null || event.requestId() <= 0
                || blank(event.requestCode()) || event.customerId() == null
                || blank(event.senderName()) || blank(event.senderPhone()) || blank(event.senderAddress())
                || blank(event.receiverName()) || blank(event.receiverPhone()) || blank(event.receiverAddress())
                || event.parcels() == null || event.parcels().isEmpty()) {
            throw new IllegalArgumentException("Invalid shipping-request.accepted event");
        }
        boolean invalidParcel = event.parcels().stream().anyMatch(p -> p == null || blank(p.description())
                || p.quantity() == null || p.quantity() <= 0);
        if (invalidParcel) throw new IllegalArgumentException("Event contains an invalid parcel");
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }

    private ShipmentResponse toResponse(Shipment shipment) {
        return new ShipmentResponse(shipment.getId(), shipment.getShipmentCode(), shipment.getTrackingNumber(),
                shipment.getSourceRequestId(), shipment.getSourceRequestCode(), shipment.getCustomerId(),
                shipment.getSenderName(), shipment.getSenderPhone(), shipment.getSenderAddress(),
                shipment.getReceiverName(), shipment.getReceiverPhone(), shipment.getReceiverAddress(),
                shipment.getDeclaredValue(), shipment.getCodAmount(), shipment.getShippingFee(), shipment.getStatus(), shipment.getCreatedAt(),
                shipment.getParcels().stream().map(p -> new ShipmentResponse.Parcel(p.getId(), p.getDescription(), p.getTrackingCode(),
                        p.getQuantity(), p.getWeightGram(), p.getLengthCm(), p.getWidthCm(), p.getHeightCm())).toList());
    }

    private String nextTrackingCode() {
        return "ATL" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
