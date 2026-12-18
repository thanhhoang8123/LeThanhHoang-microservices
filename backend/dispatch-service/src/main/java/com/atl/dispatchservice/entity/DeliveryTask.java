package com.atl.dispatchservice.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "delivery_tasks",
        indexes = @Index(name = "uq_delivery_tasks_shipment_code", columnList = "shipment_code", unique = true)
)
public class DeliveryTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_code", nullable = false, unique = true, length = 40)
    private String taskCode;

    @Column(name = "shipment_code", nullable = false, unique = true, length = 40)
    private String shipmentCode;

    @Column(name = "tracking_number", nullable = false, length = 48)
    private String trackingNumber;

    @Column(name = "source_request_id", nullable = false)
    private Long sourceRequestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private DeliveryTaskStatus status = DeliveryTaskStatus.PENDING_ASSIGNMENT;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public DeliveryTask() {
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTaskCode() { return taskCode; }
    public void setTaskCode(String taskCode) { this.taskCode = taskCode; }
    public String getShipmentCode() { return shipmentCode; }
    public void setShipmentCode(String shipmentCode) { this.shipmentCode = shipmentCode; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public Long getSourceRequestId() { return sourceRequestId; }
    public void setSourceRequestId(Long sourceRequestId) { this.sourceRequestId = sourceRequestId; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public DeliveryTaskStatus getStatus() { return status; }
    public void setStatus(DeliveryTaskStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
