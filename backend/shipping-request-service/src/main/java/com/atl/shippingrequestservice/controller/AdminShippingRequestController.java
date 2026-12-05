package com.atl.shippingrequestservice.controller;

import com.atl.shippingrequestservice.dto.request.CreateShippingRequestDto;
import com.atl.shippingrequestservice.dto.request.ParcelLineRequest;
import com.atl.shippingrequestservice.dto.request.RejectShippingRequestDto;
import com.atl.shippingrequestservice.dto.request.UpdateShippingRequestDto;
import com.atl.shippingrequestservice.dto.response.ShippingRequestParcelResponse;
import com.atl.shippingrequestservice.dto.response.ShippingRequestResponse;
import com.atl.shippingrequestservice.entity.ShippingRequestStatus;
import com.atl.shippingrequestservice.service.ShippingRequestService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@Profile("admin-demo")
public class AdminShippingRequestController {

    private final ShippingRequestService shippingRequestService;

    public AdminShippingRequestController(ShippingRequestService shippingRequestService) {
        this.shippingRequestService = shippingRequestService;
    }

    @PostMapping("/shipping-requests")
    public ResponseEntity<ShippingRequestResponse> create(@Valid @RequestBody CreateShippingRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shippingRequestService.create(dto));
    }

    @GetMapping("/shipping-requests")
    public ResponseEntity<Page<ShippingRequestResponse>> search(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) ShippingRequestStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(shippingRequestService.search(customerId, status, pageable));
    }

    @GetMapping("/shipping-requests/{id}")
    public ResponseEntity<ShippingRequestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(shippingRequestService.getById(id));
    }

    @PutMapping("/shipping-requests/{id}")
    public ResponseEntity<ShippingRequestResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateShippingRequestDto dto
    ) {
        return ResponseEntity.ok(shippingRequestService.update(id, dto));
    }

    @PostMapping("/shipping-requests/{id}/submit")
    public ResponseEntity<ShippingRequestResponse> submit(@PathVariable Long id) {
        return ResponseEntity.ok(shippingRequestService.submit(id));
    }

    @PostMapping("/shipping-requests/{id}/accept")
    public ResponseEntity<ShippingRequestResponse> accept(@PathVariable Long id) {
        return ResponseEntity.ok(shippingRequestService.accept(id));
    }

    @PostMapping("/shipping-requests/{id}/reject")
    public ResponseEntity<ShippingRequestResponse> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectShippingRequestDto dto
    ) {
        return ResponseEntity.ok(shippingRequestService.reject(id, dto));
    }

    @PostMapping("/shipping-requests/{id}/cancel")
    public ResponseEntity<ShippingRequestResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(shippingRequestService.cancel(id));
    }

    @DeleteMapping("/shipping-requests/{id}")
    public ResponseEntity<Void> deleteDraft(@PathVariable Long id) {
        shippingRequestService.deleteDraft(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/shipping-requests/{requestId}/parcels")
    public ResponseEntity<List<ShippingRequestParcelResponse>> getParcels(@PathVariable Long requestId) {
        return ResponseEntity.ok(shippingRequestService.getParcels(requestId));
    }

    @PostMapping("/shipping-requests/{requestId}/parcels")
    public ResponseEntity<ShippingRequestParcelResponse> addParcel(
            @PathVariable Long requestId,
            @Valid @RequestBody ParcelLineRequest dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shippingRequestService.addParcel(requestId, dto));
    }

    @PutMapping("/shipping-request-parcels/{parcelId}")
    public ResponseEntity<ShippingRequestParcelResponse> updateParcel(
            @PathVariable Long parcelId,
            @Valid @RequestBody ParcelLineRequest dto
    ) {
        return ResponseEntity.ok(shippingRequestService.updateParcel(parcelId, dto));
    }

    @DeleteMapping("/shipping-request-parcels/{parcelId}")
    public ResponseEntity<Void> deleteParcel(@PathVariable Long parcelId) {
        shippingRequestService.deleteParcel(parcelId);
        return ResponseEntity.noContent().build();
    }
}
