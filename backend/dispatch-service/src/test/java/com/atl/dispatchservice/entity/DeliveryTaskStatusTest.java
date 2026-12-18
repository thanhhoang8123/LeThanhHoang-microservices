package com.atl.dispatchservice.entity;

import org.junit.jupiter.api.Test;

import static com.atl.dispatchservice.entity.DeliveryTaskStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class DeliveryTaskStatusTest {
    @Test
    void followsPickupAndDeliverySequence() {
        assertTrue(ASSIGNED.canMoveTo(PICKED_UP));
        assertTrue(PICKED_UP.canMoveTo(OUT_FOR_DELIVERY));
        assertTrue(OUT_FOR_DELIVERY.canMoveTo(DELIVERED));
        assertTrue(OUT_FOR_DELIVERY.canMoveTo(FAILED_DELIVERY));
    }

    @Test
    void statusPatchCannotSkipPickupOrReplaceAssignment() {
        assertFalse(ASSIGNED.canMoveTo(DELIVERED));
        assertFalse(PICKED_UP.canMoveTo(DELIVERED));
        for (DeliveryTaskStatus next : values()) {
            assertFalse(PENDING_ASSIGNMENT.canMoveTo(next));
            assertFalse(FAILED_DELIVERY.canMoveTo(next));
            assertFalse(DELIVERED.canMoveTo(next));
            assertFalse(next.canMoveTo(ASSIGNED));
        }
    }
}
