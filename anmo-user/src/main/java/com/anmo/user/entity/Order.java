package com.anmo.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单。状态流转见 OrderStatus 状态机。
 */
@Data
@TableName("t_order")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    private Long userId;

    private Long technicianId;

    private Long serviceId;

    /** 占用的可约时段 id（取消时释放） */
    private Long availabilityId;

    /** 下单地址快照 JSON 字符串 */
    private String addressSnapshot;

    /** 预约上门时间（= 时段开始时间） */
    private LocalDateTime appointmentTime;

    /** 订单金额（元） */
    private BigDecimal amount;

    /** 订单状态，见 OrderStatus */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime paidAt;

    private LocalDateTime completedAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
