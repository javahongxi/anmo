package com.anmo.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 技师可约时段。
 */
@Data
@TableName("t_availability")
public class Availability {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long technicianId;

    private LocalDate slotDate;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /** AVAILABLE / BOOKED，见 SlotStatus */
    private String status;

    /** 占用该时段的订单 id */
    private Long orderId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
