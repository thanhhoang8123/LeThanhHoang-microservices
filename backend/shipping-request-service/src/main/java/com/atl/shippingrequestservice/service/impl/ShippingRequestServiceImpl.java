package com.atl.shippingrequestservice.service.impl;

import com.atl.shippingrequestservice.client.CustomerClient;
import com.atl.shippingrequestservice.client.dto.CustomerLookupResponse;
import com.atl.shippingrequestservice.dto.request.*;
import com.atl.shippingrequestservice.dto.response.ShippingRequestParcelResponse;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.entity.*;
import com.atl.shippingrequestservice.exception.BusinessException;
import com.atl.shippingrequestservice.exception.ResourceNotFoundException;
import com.atl.shippingrequestservice.mapper.ShippingRequestMapper;
import com.atl.shippingrequestservice.messaging.outbox.ShippingRequestOutboxService;
import com.atl.shippingrequestservice.repository.ShippingRequestParcelRepository;
import com.atl.shippingrequestservice.repository.ShippingRequestRepository;
import com.atl.shippingrequestservice.service.ShippingRequestService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class ShippingRequestServiceImpl implements ShippingRequestService {

    private final ShippingRequestRepository requestRepo;
    private final ShippingRequestParcelRepository parcelRepo;
    private final ShippingRequestMapper mapper;
    private final CustomerClient customerClient;
    private final ShippingRequestOutboxService outboxService;

    public ShippingRequestServiceImpl(
            ShippingRequestRepository requestRepo,
            ShippingRequestParcelRepository parcelRepo,
            ShippingRequestMapper mapper,
            CustomerClient customerClient,
            ShippingRequestOutboxService outboxService
    ) {
        this.requestRepo = requestRepo;
        this.parcelRepo = parcelRepo;
        this.mapper = mapper;
        this.customerClient = customerClient;
        this.outboxService = outboxService;
    }

    @Override
    public ShippingRequestResponse create(CreateShippingRequestDto dto) {
        CustomerLookupResponse customer = customerClient.getById(dto.customerId());
        if (customer.status() != CustomerLookupResponse.Status.ACTIVE) {
            throw new BusinessException(
                    "CUSTOMER_INACTIVE",
                    "Người gửi phải là khách hàng đang hoạt động",
                    HttpStatus.CONFLICT
            );
        }

        ShippingRequest entity = new ShippingRequest();
        entity.setRequestCode(generateRequestCode());
        entity.setCustomerId(dto.customerId());
        entity.setSenderName(dto.senderName().trim());
        entity.setSenderPhone(dto.senderPhone().trim());
        entity.setSenderAddress(dto.senderAddress().trim());
        entity.setReceiverName(dto.receiverName().trim());
        entity.setReceiverPhone(dto.receiverPhone().trim());
        entity.setReceiverAddress(dto.receiverAddress().trim());
        entity.setNote(clean(dto.note()));
        entity.setDeclaredValue(defaultZero(dto.declaredValue()));
        entity.setCodAmount(defaultZero(dto.codAmount()));
        entity.setEstimatedFee(defaultZero(dto.estimatedFee()));
        entity.setStatus(Boolean.TRUE.equals(dto.saveAsDraft())
                ? ShippingRequestStatus.DRAFT
                : ShippingRequestStatus.SUBMITTED);

        for (ParcelLineRequest p : dto.parcels()) {
            entity.addParcel(mapper.toParcelEntity(p));
        }

        return mapper.toResponse(requestRepo.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public ShippingRequestResponse getById(Long id) {
        return mapper.toResponse(requireRequest(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShippingRequestResponse> search(Long customerId, ShippingRequestStatus status, Pageable pageable) {
        return requestRepo.search(customerId, status, pageable).map(mapper::toResponse);
    }

    @Override
    public ShippingRequestResponse update(Long id, UpdateShippingRequestDto dto) {
        ShippingRequest entity = requireRequest(id);
        ensureEditable(entity);

        entity.setSenderName(dto.senderName().trim());
        entity.setSenderPhone(dto.senderPhone().trim());
        entity.setSenderAddress(dto.senderAddress().trim());
        entity.setReceiverName(dto.receiverName().trim());
        entity.setReceiverPhone(dto.receiverPhone().trim());
        entity.setReceiverAddress(dto.receiverAddress().trim());
        entity.setNote(clean(dto.note()));
        if (dto.declaredValue() != null) {
            entity.setDeclaredValue(dto.declaredValue());
        }
        if (dto.codAmount() != null) {
            entity.setCodAmount(dto.codAmount());
        }
        if (dto.estimatedFee() != null) {
            entity.setEstimatedFee(dto.estimatedFee());
        }
        if (dto.parcels() != null) {
            if (dto.parcels().isEmpty()) {
                throw new BusinessException("EMPTY_PARCELS", "Yêu cầu gửi hàng phải có ít nhất 1 kiện", HttpStatus.BAD_REQUEST);
            }
            entity.clearParcels();
            for (ParcelLineRequest p : dto.parcels()) {
                entity.addParcel(mapper.toParcelEntity(p));
            }
        }

        return mapper.toResponse(requestRepo.save(entity));
    }

    @Override
    public ShippingRequestResponse submit(Long id) {
        ShippingRequest entity = requireRequest(id);
        if (entity.getStatus() != ShippingRequestStatus.DRAFT) {
            throw new BusinessException(
                    "INVALID_STATE_TRANSITION",
                    "Chỉ có thể gửi duyệt yêu cầu ở trạng thái DRAFT (hiện tại: " + entity.getStatus() + ")",
                    HttpStatus.CONFLICT
            );
        }
        entity.setStatus(ShippingRequestStatus.SUBMITTED);
        return mapper.toResponse(requestRepo.save(entity));
    }

    @Override
    public ShippingRequestResponse accept(Long id) {
        ShippingRequest entity = requireRequest(id);
        if (entity.getStatus() != ShippingRequestStatus.SUBMITTED
                && entity.getStatus() != ShippingRequestStatus.UNDER_REVIEW) {
            throw new BusinessException(
                    "INVALID_STATE_TRANSITION",
                    "Chỉ có thể chấp nhận yêu cầu ở trạng thái SUBMITTED hoặc UNDER_REVIEW (hiện tại: " + entity.getStatus() + ")",
                    HttpStatus.CONFLICT
            );
        }
        entity.setStatus(ShippingRequestStatus.ACCEPTED);
        entity.setRejectionReason(null);
        ShippingRequest accepted = requestRepo.save(entity);
        outboxService.queueAccepted(accepted);
        return mapper.toResponse(accepted);
    }

    @Override
    public void attachShipment(Long id, String shipmentId) {
        ShippingRequest entity = requireRequest(id);
        if (entity.getStatus() != ShippingRequestStatus.ACCEPTED) {
            throw new BusinessException(
                    "REQUEST_NOT_ACCEPTED",
                    "Chỉ có thể liên kết Shipment với Shipping Request đã được chấp nhận",
                    HttpStatus.CONFLICT
            );
        }
        if (entity.getShipmentId() != null && !entity.getShipmentId().equals(shipmentId)) {
            throw new BusinessException(
                    "SHIPMENT_ALREADY_LINKED",
                    "Shipping Request đã được liên kết với một Shipment khác",
                    HttpStatus.CONFLICT
            );
        }
        entity.setShipmentId(shipmentId);
        requestRepo.save(entity);
    }

    @Override
    public ShippingRequestResponse reject(Long id, RejectShippingRequestDto dto) {
        ShippingRequest entity = requireRequest(id);
        if (entity.getStatus() != ShippingRequestStatus.SUBMITTED
                && entity.getStatus() != ShippingRequestStatus.UNDER_REVIEW) {
            throw new BusinessException(
                    "INVALID_STATE_TRANSITION",
                    "Chỉ có thể từ chối yêu cầu ở trạng thái SUBMITTED hoặc UNDER_REVIEW (hiện tại: " + entity.getStatus() + ")",
                    HttpStatus.CONFLICT
            );
        }
        entity.setStatus(ShippingRequestStatus.REJECTED);
        entity.setRejectionReason(dto.rejectionReason().trim());
        return mapper.toResponse(requestRepo.save(entity));
    }

    @Override
    public ShippingRequestResponse cancel(Long id) {
        ShippingRequest entity = requireRequest(id);
        if (entity.getShipmentId() != null) {
            throw new BusinessException(
                    "REQUEST_ALREADY_CONVERTED",
                    "Không thể hủy yêu cầu đã chuyển thành vận đơn (shipmentId=" + entity.getShipmentId() + ")",
                    HttpStatus.CONFLICT
            );
        }
        if (entity.getStatus() == ShippingRequestStatus.ACCEPTED
                || entity.getStatus() == ShippingRequestStatus.REJECTED
                || entity.getStatus() == ShippingRequestStatus.CANCELLED) {
            throw new BusinessException(
                    "INVALID_STATE_TRANSITION",
                    "Không thể hủy yêu cầu ở trạng thái " + entity.getStatus(),
                    HttpStatus.CONFLICT
            );
        }
        entity.setStatus(ShippingRequestStatus.CANCELLED);
        return mapper.toResponse(requestRepo.save(entity));
    }

    @Override
    public void deleteDraft(Long id) {
        ShippingRequest entity = requireRequest(id);
        if (entity.getStatus() != ShippingRequestStatus.DRAFT || entity.getShipmentId() != null) {
            throw new BusinessException(
                    "REQUEST_NOT_DELETABLE",
                    "Chỉ có thể xóa Shipping Request ở trạng thái DRAFT chưa tạo Shipment",
                    HttpStatus.CONFLICT
            );
        }
        // Parcel rows are removed through the existing cascade/orphan-removal relationship.
        requestRepo.delete(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShippingRequestParcelResponse> getParcels(Long requestId) {
        if (!requestRepo.existsById(requestId)) {
            throw new ResourceNotFoundException("SHIPPING_REQUEST_NOT_FOUND", "Không tìm thấy yêu cầu gửi hàng: " + requestId);
        }
        return parcelRepo.findByShippingRequestIdOrderByIdAsc(requestId).stream()
                .map(mapper::toParcelResponse)
                .toList();
    }

    @Override
    public ShippingRequestParcelResponse addParcel(Long requestId, ParcelLineRequest dto) {
        ShippingRequest entity = requireRequest(requestId);
        ensureEditable(entity);
        ShippingRequestParcel parcel = mapper.toParcelEntity(dto);
        parcel.setShippingRequest(entity);
        return mapper.toParcelResponse(parcelRepo.save(parcel));
    }

    @Override
    public ShippingRequestParcelResponse updateParcel(Long parcelId, ParcelLineRequest dto) {
        ShippingRequestParcel parcel = requireParcel(parcelId);
        ensureEditable(parcel.getShippingRequest());
        mapper.updateParcelEntity(parcel, dto);
        return mapper.toParcelResponse(parcelRepo.save(parcel));
    }

    @Override
    public void deleteParcel(Long parcelId) {
        ShippingRequestParcel parcel = requireParcel(parcelId);
        ShippingRequest request = parcel.getShippingRequest();
        ensureEditable(request);
        if (parcelRepo.countByShippingRequestId(request.getId()) <= 1) {
            throw new BusinessException(
                    "LAST_PARCEL_CANNOT_BE_DELETED",
                    "Không thể xóa kiện cuối cùng của yêu cầu gửi hàng",
                    HttpStatus.CONFLICT
            );
        }
        parcelRepo.delete(parcel);
    }

    private ShippingRequest requireRequest(Long id) {
        return requestRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SHIPPING_REQUEST_NOT_FOUND", "Không tìm thấy yêu cầu gửi hàng: " + id));
    }

    private ShippingRequestParcel requireParcel(Long id) {
        return parcelRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PARCEL_NOT_FOUND", "Không tìm thấy kiện dự kiến: " + id));
    }

    private void ensureEditable(ShippingRequest entity) {
        if (entity.getStatus() != ShippingRequestStatus.DRAFT
                && entity.getStatus() != ShippingRequestStatus.SUBMITTED) {
            throw new BusinessException(
                    "REQUEST_NOT_EDITABLE",
                    "Chỉ có thể chỉnh sửa yêu cầu ở trạng thái DRAFT hoặc SUBMITTED (hiện tại: " + entity.getStatus() + ")",
                    HttpStatus.CONFLICT
            );
        }
    }

    private String generateRequestCode() {
        String code;
        do {
            int rand = ThreadLocalRandom.current().nextInt(100000, 999999);
            code = "SR-" + Instant.now().getEpochSecond() + "-" + rand;
        } while (requestRepo.existsByRequestCode(code));
        return code;
    }

    private static BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
