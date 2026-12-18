package com.atl.dispatchservice.service;

import com.atl.dispatchservice.dto.DriverRequest;
import com.atl.dispatchservice.dto.DriverResponse;
import com.atl.dispatchservice.entity.Driver;
import com.atl.dispatchservice.entity.DriverStatus;
import com.atl.dispatchservice.exception.BusinessException;
import com.atl.dispatchservice.exception.ResourceNotFoundException;
import com.atl.dispatchservice.repository.DriverRepository;
import com.atl.dispatchservice.repository.DeliveryTaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class DriverService {
    private final DriverRepository driverRepository;

    private final DeliveryTaskRepository taskRepository;

    public DriverService(DriverRepository driverRepository, DeliveryTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
        this.driverRepository = driverRepository;
    }

    @Transactional(readOnly = true)
    public Page<DriverResponse> search(DriverStatus status, Pageable pageable) {
        Page<Driver> page = status == null
                ? driverRepository.findAll(pageable)
                : driverRepository.findByStatus(status, pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public DriverResponse getById(Long id) {
        return toResponse(requireDriver(id));
    }

    public DriverResponse create(DriverRequest dto) {
        String phone = dto.phone().trim();
        if (driverRepository.existsByPhone(phone)) {
            throw new BusinessException("DRIVER_PHONE_EXISTS", "Số điện thoại tài xế đã tồn tại", HttpStatus.CONFLICT);
        }
        Driver driver = new Driver();
        driver.setDriverCode(generateDriverCode());
        driver.setFullName(dto.fullName().trim());
        driver.setPhone(phone);
        driver.setVehiclePlate(dto.vehiclePlate().trim().toUpperCase());
        driver.setZone(dto.zone().trim());
        if (dto.status() == DriverStatus.BUSY) {
            throw new BusinessException("INVALID_DRIVER_STATUS", "Chỉ phân công mới đặt tài xế bận", HttpStatus.CONFLICT);
        }
        driver.setStatus(dto.status() == null ? DriverStatus.AVAILABLE : dto.status());
        return toResponse(driverRepository.save(driver));
    }

    public DriverResponse update(Long id, DriverRequest dto) {
        Driver driver = requireDriver(id);
        String phone = dto.phone().trim();
        if (driverRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new BusinessException("DRIVER_PHONE_EXISTS", "Số điện thoại tài xế đã thuộc về tài xế khác", HttpStatus.CONFLICT);
        }
        driver.setFullName(dto.fullName().trim());
        driver.setPhone(phone);
        driver.setVehiclePlate(dto.vehiclePlate().trim().toUpperCase());
        driver.setZone(dto.zone().trim());
        if (dto.status() != null && dto.status() != driver.getStatus()) {
            if (dto.status() == DriverStatus.BUSY || driver.getStatus() == DriverStatus.BUSY) {
                throw new BusinessException("INVALID_DRIVER_STATUS", "Trạng thái BUSY do nhiệm vụ quản lý", HttpStatus.CONFLICT);
            }
            driver.setStatus(dto.status());
        }
        return toResponse(driverRepository.save(driver));
    }

    public void delete(Long id) {
        Driver driver = requireDriver(id);
        if (driver.getStatus() == DriverStatus.BUSY) {
            throw new BusinessException("DRIVER_BUSY", "Không thể xóa tài xế đang bận giao hàng", HttpStatus.CONFLICT);
        }
        if (taskRepository.existsByDriverId(id)) {
            throw new BusinessException("DRIVER_HAS_TASKS", "Tài xế có lịch sử giao hàng. Hãy chuyển sang OFFLINE.", HttpStatus.CONFLICT);
        }
        driverRepository.delete(driver);
    }

    public Driver requireDriver(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DRIVER_NOT_FOUND", "Không tìm thấy tài xế: " + id));
    }

    private String generateDriverCode() {
        String code;
        do {
            code = "DRV-" + ThreadLocalRandom.current().nextInt(10000, 99999);
        } while (driverRepository.existsByDriverCode(code));
        return code;
    }

    private DriverResponse toResponse(Driver d) {
        return new DriverResponse(
                d.getId(), d.getDriverCode(), d.getFullName(), d.getPhone(),
                d.getVehiclePlate(), d.getZone(), d.getStatus(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }
}
