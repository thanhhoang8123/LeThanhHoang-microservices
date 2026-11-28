package com.atl.shippingrequestservice.mapper;

import com.atl.shippingrequestservice.dto.request.ParcelLineRequest;
import com.atl.shippingrequestservice.dto.response.ShippingRequestParcelResponse;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.entity.ShippingRequest;
import com.atl.shippingrequestservice.entity.ShippingRequestParcel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShippingRequestMapper {

    public ShippingRequestResponse toResponse(ShippingRequest entity) {
        List<ShippingRequestParcelResponse> parcelResponses = entity.getParcels().stream()
                .map(this::toParcelResponse)
                .toList();

        return new ShippingRequestResponse(
                entity.getId(),
                entity.getRequestCode(),
                entity.getCustomerId(),
                entity.getSenderName(),
                entity.getSenderPhone(),
                entity.getSenderAddress(),
                entity.getReceiverName(),
                entity.getReceiverPhone(),
                entity.getReceiverAddress(),
                entity.getNote(),
                entity.getDeclaredValue(),
                entity.getCodAmount(),
                entity.getEstimatedFee(),
                entity.getStatus(),
                entity.getShipmentId(),
                entity.getRejectionReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                parcelResponses
        );
    }

    public ShippingRequestParcelResponse toParcelResponse(ShippingRequestParcel parcel) {
        return new ShippingRequestParcelResponse(
                parcel.getId(),
                parcel.getShippingRequest().getId(),
                parcel.getDescription(),
                parcel.getQuantity(),
                parcel.getWeightGram(),
                parcel.getLengthCm(),
                parcel.getWidthCm(),
                parcel.getHeightCm(),
                parcel.getCreatedAt()
        );
    }

    public ShippingRequestParcel toParcelEntity(ParcelLineRequest req) {
        ShippingRequestParcel parcel = new ShippingRequestParcel();
        parcel.setDescription(req.description().trim());
        parcel.setQuantity(req.quantity());
        parcel.setWeightGram(req.weightGram());
        parcel.setLengthCm(req.lengthCm());
        parcel.setWidthCm(req.widthCm());
        parcel.setHeightCm(req.heightCm());
        return parcel;
    }

    public void updateParcelEntity(ShippingRequestParcel parcel, ParcelLineRequest req) {
        parcel.setDescription(req.description().trim());
        parcel.setQuantity(req.quantity());
        parcel.setWeightGram(req.weightGram());
        parcel.setLengthCm(req.lengthCm());
        parcel.setWidthCm(req.widthCm());
        parcel.setHeightCm(req.heightCm());
    }
}
