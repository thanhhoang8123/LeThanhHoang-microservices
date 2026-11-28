package com.atl.shippingrequestservice.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "shipping_requests",
        indexes = {
                @Index(name = "idx_shipping_requests_customer_id", columnList = "customer_id"),
                @Index(name = "idx_shipping_requests_status", columnList = "status"),
                @Index(name = "idx_shipping_requests_created_at", columnList = "created_at")
        }
)
public class ShippingRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_code", nullable = false, unique = true, length = 32)
    private String requestCode;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "sender_name", nullable = false, length = 150)
    private String senderName;

    @Column(name = "sender_phone", nullable = false, length = 20)
    private String senderPhone;

    @Column(name = "sender_address", nullable = false, length = 500)
    private String senderAddress;

    @Column(name = "receiver_name", nullable = false, length = 150)
    private String receiverName;

    @Column(name = "receiver_phone", nullable = false, length = 20)
    private String receiverPhone;

    @Column(name = "receiver_address", nullable = false, length = 500)
    private String receiverAddress;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "declared_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal declaredValue = BigDecimal.ZERO;

    @Column(name = "cod_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal codAmount = BigDecimal.ZERO;

    @Column(name = "estimated_fee", nullable = false, precision = 18, scale = 2)
    private BigDecimal estimatedFee = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private ShippingRequestStatus status = ShippingRequestStatus.SUBMITTED;

    @Column(name = "shipment_id", length = 64)
    private String shipmentId;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "shippingRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ShippingRequestParcel> parcels = new ArrayList<>();

    public ShippingRequest() {
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
        if (this.declaredValue == null) {
            this.declaredValue = BigDecimal.ZERO;
        }
        if (this.codAmount == null) {
            this.codAmount = BigDecimal.ZERO;
        }
        if (this.estimatedFee == null) {
            this.estimatedFee = BigDecimal.ZERO;
        }
        if (this.status == null) {
            this.status = ShippingRequestStatus.SUBMITTED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void addParcel(ShippingRequestParcel parcel) {
        parcel.setShippingRequest(this);
        this.parcels.add(parcel);
    }

    public void clearParcels() {
        for (ShippingRequestParcel parcel : this.parcels) {
            parcel.setShippingRequest(null);
        }
        this.parcels.clear();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getSenderAddress() {
        return senderAddress;
    }

    public void setSenderAddress(String senderAddress) {
        this.senderAddress = senderAddress;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public BigDecimal getDeclaredValue() {
        return declaredValue;
    }

    public void setDeclaredValue(BigDecimal declaredValue) {
        this.declaredValue = declaredValue;
    }

    public BigDecimal getCodAmount() {
        return codAmount;
    }

    public void setCodAmount(BigDecimal codAmount) {
        this.codAmount = codAmount;
    }

    public BigDecimal getEstimatedFee() {
        return estimatedFee;
    }

    public void setEstimatedFee(BigDecimal estimatedFee) {
        this.estimatedFee = estimatedFee;
    }

    public ShippingRequestStatus getStatus() {
        return status;
    }

    public void setStatus(ShippingRequestStatus status) {
        this.status = status;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ShippingRequestParcel> getParcels() {
        return parcels;
    }

    public void setParcels(List<ShippingRequestParcel> parcels) {
        this.parcels = parcels;
    }
}
