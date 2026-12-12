package com.atl.shipmentservice.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "shipment_parcels")
public class ShipmentParcel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 48)
    private String trackingCode;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "weight_gram")
    private Integer weightGram;

    @Column(name = "length_cm", precision = 8, scale = 2)
    private BigDecimal lengthCm;

    @Column(name = "width_cm", precision = 8, scale = 2)
    private BigDecimal widthCm;

    @Column(name = "height_cm", precision = 8, scale = 2)
    private BigDecimal heightCm;

    protected ShipmentParcel() {
    }

    public ShipmentParcel(String description, String trackingCode, Integer quantity, Integer weightGram,
                          BigDecimal lengthCm, BigDecimal widthCm, BigDecimal heightCm) {
        this.description = description;
        this.trackingCode = trackingCode;
        this.quantity = quantity;
        this.weightGram = weightGram;
        this.lengthCm = lengthCm;
        this.widthCm = widthCm;
        this.heightCm = heightCm;
    }

    public void setShipment(Shipment shipment) { this.shipment = shipment; }
    public Long getId() { return id; }
    public String getDescription() { return description; }
    public String getTrackingCode() { return trackingCode; }
    public Integer getQuantity() { return quantity; }
    public Integer getWeightGram() { return weightGram; }
    public BigDecimal getLengthCm() { return lengthCm; }
    public BigDecimal getWidthCm() { return widthCm; }
    public BigDecimal getHeightCm() { return heightCm; }
}
