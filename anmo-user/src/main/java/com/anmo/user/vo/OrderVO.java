package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单展示（列表与详情共用）。
 */
@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    /** 见 OrderStatus */
    private String status;
    private BigDecimal amount;
    private LocalDateTime appointmentTime;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;

    private Long technicianId;
    private String technicianName;
    private String technicianAvatar;

    private Long serviceId;
    private String serviceTitle;
    private Integer serviceDurationMin;

    /** 下单地址快照 */
    private AddressVO address;
}
