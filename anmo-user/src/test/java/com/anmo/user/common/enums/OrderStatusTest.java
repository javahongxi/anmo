package com.anmo.user.common.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void legalTransitions() {
        assertTrue(OrderStatus.PENDING_PAYMENT.canTransferTo(OrderStatus.PAID));
        assertTrue(OrderStatus.PENDING_PAYMENT.canTransferTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.PAID.canTransferTo(OrderStatus.COMPLETED));
        assertTrue(OrderStatus.PAID.canTransferTo(OrderStatus.REFUNDING));
        assertTrue(OrderStatus.COMPLETED.canTransferTo(OrderStatus.REVIEWED));
        assertTrue(OrderStatus.REFUNDING.canTransferTo(OrderStatus.REFUNDED));
    }

    @Test
    void illegalTransitions() {
        // 未支付不能直接完成/评价
        assertFalse(OrderStatus.PENDING_PAYMENT.canTransferTo(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.PENDING_PAYMENT.canTransferTo(OrderStatus.REVIEWED));
        // 终态不可再迁移
        assertFalse(OrderStatus.CANCELLED.canTransferTo(OrderStatus.PAID));
        assertFalse(OrderStatus.REVIEWED.canTransferTo(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.REFUNDED.canTransferTo(OrderStatus.PAID));
        // 不能跳级/回退
        assertFalse(OrderStatus.PAID.canTransferTo(OrderStatus.REVIEWED));
        assertFalse(OrderStatus.COMPLETED.canTransferTo(OrderStatus.PAID));
        assertFalse(OrderStatus.PAID.canTransferTo(OrderStatus.CANCELLED));
    }

    @Test
    void finalStates() {
        assertTrue(OrderStatus.REVIEWED.isFinal());
        assertTrue(OrderStatus.CANCELLED.isFinal());
        assertTrue(OrderStatus.REFUNDED.isFinal());
        assertFalse(OrderStatus.PENDING_PAYMENT.isFinal());
        assertFalse(OrderStatus.PAID.isFinal());
    }
}
