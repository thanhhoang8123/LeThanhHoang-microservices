package com.atl.dispatchservice.scheduler;

import com.atl.contract.shipping.PendingDispatchSummaryEvent;
import com.atl.dispatchservice.entity.DeliveryTaskStatus;
import com.atl.dispatchservice.entity.DriverStatus;
import com.atl.dispatchservice.messaging.MessagingContract;
import com.atl.dispatchservice.repository.DeliveryTaskRepository;
import com.atl.dispatchservice.repository.DriverRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class DispatchMonitorScheduler {
    private static final Logger log = LoggerFactory.getLogger(DispatchMonitorScheduler.class);

    private final DeliveryTaskRepository taskRepository;
    private final DriverRepository driverRepository;
    private final RabbitTemplate rabbitTemplate;

    public DispatchMonitorScheduler(
            DeliveryTaskRepository taskRepository,
            DriverRepository driverRepository,
            RabbitTemplate rabbitTemplate
    ) {
        this.taskRepository = taskRepository;
        this.driverRepository = driverRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${app.dispatch.monitor.fixed-delay-ms:60000}")
    public void reportPendingTasks() {
        long pendingTasks = taskRepository.countByStatus(DeliveryTaskStatus.PENDING_ASSIGNMENT);
        long availableDrivers = driverRepository.countByStatus(DriverStatus.AVAILABLE);
        log.info("[Scheduler] Thống kê điều phối: {} nhiệm vụ chờ phân công | {} tài xế sẵn sàng",
                pendingTasks, availableDrivers);

        if (pendingTasks > 0) {
            String summary = String.format("Có %d nhiệm vụ chưa được phân công (%d tài xế đang rảnh)",
                    pendingTasks, availableDrivers);
            PendingDispatchSummaryEvent event = new PendingDispatchSummaryEvent(
                    UUID.randomUUID(), pendingTasks, availableDrivers, summary, Instant.now()
            );
            rabbitTemplate.convertAndSend(
                    MessagingContract.EXCHANGE,
                    MessagingContract.DISPATCH_PENDING_SUMMARY,
                    event
            );
        }
    }

    @RabbitListener(queues = MessagingContract.DISPATCH_PENDING_ALERTS_QUEUE)
    public void handlePendingAlert(PendingDispatchSummaryEvent event) {
        log.warn("[Dispatch Alert Consumer] Nhận cảnh báo định kỳ: {} (generatedAt={})",
                event.summary(), event.generatedAt());
    }
}
