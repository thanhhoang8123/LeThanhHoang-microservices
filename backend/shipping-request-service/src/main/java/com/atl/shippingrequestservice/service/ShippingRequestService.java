package com.atl.shippingrequestservice.service;

import com.atl.shippingrequestservice.dto.request.*;
import com.atl.shippingrequestservice.dto.response.ShippingRequestParcelResponse;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.entity.ShippingRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ShippingRequestService {

    ShippingRequestResponse create(CreateShippingRequestDto dto);

    ShippingRequestResponse getById(Long id);

    Page<ShippingRequestResponse> search(Long customerId, ShippingRequestStatus status, Pageable pageable);

    ShippingRequestResponse update(Long id, UpdateShippingRequestDto dto);

    ShippingRequestResponse submit(Long id);

    ShippingRequestResponse accept(Long id);
    void attachShipment(Long id, String shipmentId);

    ShippingRequestResponse reject(Long id, RejectShippingRequestDto dto);

    ShippingRequestResponse cancel(Long id);

    void deleteDraft(Long id);

    List<ShippingRequestParcelResponse> getParcels(Long requestId);

    ShippingRequestParcelResponse addParcel(Long requestId, ParcelLineRequest dto);

    ShippingRequestParcelResponse updateParcel(Long parcelId, ParcelLineRequest dto);

    void deleteParcel(Long parcelId);
}
