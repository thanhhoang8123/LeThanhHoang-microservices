package com.atl.contract.shipping;

import java.time.Instant;
import java.util.UUID;

public record PendingDispatchSummaryEvent(
        UUID eventId,
        long pendingTasks,
        long availableDrivers,
        String summary,
        Instant generatedAt
) {
}
