package com.atl.dispatchservice.service;

import com.atl.contract.shipping.DeliveryStatusUpdatedEvent;
import com.atl.contract.shipping.ShipmentCreatedEvent;
import com.atl.dispatchservice.client.ShipmentClient;
import com.atl.dispatchservice.client.ShipmentLookupResponse;
import com.atl.dispatchservice.dto.AssignDriverRequest;
import com.atl.dispatchservice.dto.DeliveryTaskResponse;
import com.atl.dispatchservice.dto.UpdateTaskStatusRequest;
import com.atl.dispatchservice.entity.DeliveryTask;
import com.atl.dispatchservice.entity.DeliveryTaskStatus;
import com.atl.dispatchservice.entity.Driver;
import com.atl.dispatchservice.entity.DriverStatus;
import com.atl.dispatchservice.exception.BusinessException;
import com.atl.dispatchservice.exception.ResourceNotFoundException;
import com.atl.dispatchservice.messaging.MessagingContract;
import com.atl.dispatchservice.repository.DeliveryTaskRepository;
import com.atl.dispatchservice.repository.DriverRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class DeliveryTaskService {
    private static final Logger log = LoggerFactory.getLogger(DeliveryTaskService.class);

    private final DeliveryTaskRepository taskRepository;
    private final DriverRepository driverRepository;
    private final DriverService driverService;
    private final ShipmentClient shipmentClient;
    private final RabbitTemplate rabbitTemplate;

    public DeliveryTaskService(
            DeliveryTaskRepository taskRepository,
            DriverRepository driverRepository,
            DriverService driverService,
            ShipmentClient shipmentClient,
            RabbitTemplate rabbitTemplate
    ) {
        this.taskRepository = taskRepository;
        this.driverRepository = driverRepository;
        this.driverService = driverService;
        this.shipmentClient = shipmentClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public DeliveryTask createFromShipmentCreated(ShipmentCreatedEvent event) {
        if (event == null || event.shipmentId() == null || event.shipmentId().isBlank()
                || event.trackingNumber() == null || event.trackingNumber().isBlank()
                || event.requestId() == null) {
            throw new IllegalArgumentException("Invalid shipment.created event payload");
        }
        return taskRepository.findByShipmentCode(event.shipmentId()).orElseGet(() -> {
            DeliveryTask task = new DeliveryTask();
            task.setTaskCode("TSK-" + event.shipmentId());
            task.setShipmentCode(event.shipmentId());
            task.setTrackingNumber(event.trackingNumber());
            task.setSourceRequestId(event.requestId());
            task.setStatus(DeliveryTaskStatus.PENDING_ASSIGNMENT);
            task.setNote("Tạo tự động từ sự kiện shipment.created qua RabbitMQ");
            DeliveryTask saved = taskRepository.save(task);
            log.info("Created delivery task {} for shipment {}", saved.getTaskCode(), saved.getShipmentCode());
            return saved;
        });
    }

    @Transactional(readOnly = true)
    public Page<DeliveryTaskResponse> search(DeliveryTaskStatus status, Long driverId, Pageable pageable) {
        Page<DeliveryTask> page;
        if (driverId != null) {
            page = taskRepository.findByDriverId(driverId, pageable);
        } else if (status != null) {
            page = taskRepository.findByStatus(status, pageable);
        } else {
            page = taskRepository.findAll(pageable);
        }
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public DeliveryTaskResponse getById(Long id) {
        return toResponse(requireTask(id));
    }

    public DeliveryTaskResponse assignDriver(Long taskId, AssignDriverRequest request) {
        DeliveryTask task = requireTask(taskId);
        if (task.getStatus() == DeliveryTaskStatus.DELIVERED) {
            throw new BusinessException("TASK_COMPLETED", "Không thể phân công lại nhiệm vụ đã giao thành công", HttpStatus.CONFLICT);
        }

        if (task.getStatus() != DeliveryTaskStatus.PENDING_ASSIGNMENT
                && task.getStatus() != DeliveryTaskStatus.FAILED_DELIVERY) {
            throw new BusinessException("TASK_ALREADY_ASSIGNED", "Nhiệm vụ đang được thực hiện", HttpStatus.CONFLICT);
        }

        // Giao tiếp đồng bộ RestClient: xác minh vận đơn bên Shipment Service còn hợp lệ
        ShipmentLookupResponse shipment = shipmentClient.getByTrackingNumber(task.getTrackingNumber());
        if ("DELIVERED".equals(shipment.status()) || "CANCELLED".equals(shipment.status())) {
            throw new BusinessException(
                    "SHIPMENT_NOT_ASSIGNABLE",
                    "Vận đơn " + shipment.shipmentCode() + " đang ở trạng thái " + shipment.status() + ", không thể phân công tài xế",
                    HttpStatus.CONFLICT
            );
        }

        Driver driver = driverService.requireDriver(request.driverId());
        if (driver.getStatus() == DriverStatus.OFFLINE) {
            throw new BusinessException("DRIVER_OFFLINE", "Tài xế đang OFFLINE, không thể nhận nhiệm vụ", HttpStatus.CONFLICT);
        }

        if (driver.getStatus() == DriverStatus.BUSY) {
            throw new BusinessException("DRIVER_BUSY", "Tài xế đang thực hiện nhiệm vụ khác", HttpStatus.CONFLICT);
        }
        task.setFailureReason(null);
        task.setDriver(driver);
        task.setStatus(DeliveryTaskStatus.ASSIGNED);
        if (request.note() != null && !request.note().isBlank()) {
            task.setNote(request.note().trim());
        }
        driver.setStatus(DriverStatus.BUSY);
        driverRepository.save(driver);
        DeliveryTask saved = taskRepository.save(task);

        publishStatusEvent(saved);
        return toResponse(saved);
    }

    public DeliveryTaskResponse updateStatus(Long taskId, UpdateTaskStatusRequest request) {
        DeliveryTask task = requireTask(taskId);
        if (task.getDriver() == null) {
            throw new BusinessException("TASK_UNASSIGNED", "Cần phân công tài xế trước khi cập nhật trạng thái giao hàng", HttpStatus.CONFLICT);
        }
        if (task.getStatus() == DeliveryTaskStatus.DELIVERED) {
            throw new BusinessException("TASK_COMPLETED", "Nhiệm vụ đã hoàn tất giao hàng", HttpStatus.CONFLICT);
        }
        if (!task.getStatus().canMoveTo(request.status())) {
            throw new BusinessException("INVALID_TASK_TRANSITION",
                    "Không thể chuyển từ " + task.getStatus() + " sang " + request.status(), HttpStatus.CONFLICT);
        }
        if (request.status() == DeliveryTaskStatus.FAILED_DELIVERY
                && (request.failureReason() == null || request.failureReason().isBlank())) {
            throw new BusinessException("FAILURE_REASON_REQUIRED", "Bắt buộc nhập lý do khi giao hàng thất bại", HttpStatus.BAD_REQUEST);
        }

        task.setStatus(request.status());
        task.setFailureReason(request.status() == DeliveryTaskStatus.FAILED_DELIVERY
                ? request.failureReason().trim() : null);
        if (request.note() != null && !request.note().isBlank()) {
            task.setNote(request.note().trim());
        }

        if (request.status() == DeliveryTaskStatus.DELIVERED || request.status() == DeliveryTaskStatus.FAILED_DELIVERY) {
            Driver driver = task.getDriver();
            driver.setStatus(DriverStatus.AVAILABLE);
            driverRepository.save(driver);
        }

        DeliveryTask saved = taskRepository.save(task);
        publishStatusEvent(saved);
        return toResponse(saved);
    }

    private void publishStatusEvent(DeliveryTask task) {
        DeliveryStatusUpdatedEvent event = new DeliveryStatusUpdatedEvent(
                UUID.randomUUID(),
                task.getShipmentCode(),
                task.getTrackingNumber(),
                task.getDriver() == null ? null : task.getDriver().getId(),
                task.getStatus().name(),
                task.getFailureReason(),
                Instant.now()
        );
        rabbitTemplate.convertAndSend(MessagingContract.EXCHANGE, MessagingContract.DELIVERY_STATUS_UPDATED, event);
        log.info("Published delivery.status-updated for shipment {} -> {}", task.getShipmentCode(), task.getStatus());
    }

    private DeliveryTask requireTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DELIVERY_TASK_NOT_FOUND", "Không tìm thấy nhiệm vụ giao hàng: " + id));
    }

    private DeliveryTaskResponse toResponse(DeliveryTask task) {
        Driver d = task.getDriver();
        return new DeliveryTaskResponse(
                task.getId(),
                task.getTaskCode(),
                task.getShipmentCode(),
                task.getTrackingNumber(),
                task.getSourceRequestId(),
                d == null ? null : d.getId(),
                d == null ? null : d.getDriverCode(),
                d == null ? null : d.getFullName(),
                d == null ? null : d.getPhone(),
                task.getStatus(),
                task.getNote(),
                task.getFailureReason(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
