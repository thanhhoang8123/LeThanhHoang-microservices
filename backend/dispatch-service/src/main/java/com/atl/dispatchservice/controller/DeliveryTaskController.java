package com.atl.dispatchservice.controller;

import com.atl.dispatchservice.dto.AssignDriverRequest;
import com.atl.dispatchservice.dto.DeliveryTaskResponse;
import com.atl.dispatchservice.dto.UpdateTaskStatusRequest;
import com.atl.dispatchservice.entity.DeliveryTaskStatus;
import com.atl.dispatchservice.service.DeliveryTaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/delivery-tasks")
public class DeliveryTaskController {
    private final DeliveryTaskService deliveryTaskService;

    public DeliveryTaskController(DeliveryTaskService deliveryTaskService) {
        this.deliveryTaskService = deliveryTaskService;
    }

    @GetMapping
    public Page<DeliveryTaskResponse> search(
            @RequestParam(required = false) DeliveryTaskStatus status,
            @RequestParam(required = false) Long driverId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return deliveryTaskService.search(status, driverId, pageable);
    }

    @GetMapping("/{id}")
    public DeliveryTaskResponse getById(@PathVariable Long id) {
        return deliveryTaskService.getById(id);
    }

    @PostMapping("/{id}/assign")
    public DeliveryTaskResponse assignDriver(
            @PathVariable Long id,
            @Valid @RequestBody AssignDriverRequest request
    ) {
        return deliveryTaskService.assignDriver(id, request);
    }

    @PatchMapping("/{id}/status")
    public DeliveryTaskResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        return deliveryTaskService.updateStatus(id, request);
    }
}
