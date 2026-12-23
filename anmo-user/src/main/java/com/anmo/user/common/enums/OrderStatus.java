package com.anmo.user.common.enums;

import java.util.Map;
import java.util.Set;

/**
 * 订单状态机。
 * <p>
 * 主链路：PENDING_PAYMENT -> PAID -> COMPLETED -> REVIEWED
 * <br>
 * 分支：PENDING_PAYMENT -> CANCELLED；PAID -> REFUNDING -> REFUNDED（一期预留）
 */
public enum OrderStatus {

    /** 待付款 */
    PENDING_PAYMENT,
    /** 已支付/待服务 */
    PAID,
    /** 已完成（可评价） */
    COMPLETED,
    /** 已评价 */
    REVIEWED,
    /** 已取消 */
    CANCELLED,
    /** 退款中（预留） */
    REFUNDING,
    /** 已退款（预留） */
    REFUNDED;

    /** 合法迁移表 */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            PENDING_PAYMENT, Set.of(PAID, CANCELLED),
            PAID, Set.of(COMPLETED, REFUNDING),
            COMPLETED, Set.of(REVIEWED),
            REVIEWED, Set.of(),
            CANCELLED, Set.of(),
            REFUNDING, Set.of(REFUNDED),
            REFUNDED, Set.of()
    );

    public boolean canTransferTo(OrderStatus target) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    /** 是否终态 */
    public boolean isFinal() {
        return TRANSITIONS.getOrDefault(this, Set.of()).isEmpty();
    }
}
