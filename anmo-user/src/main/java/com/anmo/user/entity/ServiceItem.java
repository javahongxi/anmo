package com.anmo.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务项目/套餐（技师可提供的服务项）。
 */
@Data
@TableName("t_service")
public class ServiceItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long technicianId;

    /** 服务名称 */
    private String title;

    /** 时长（分钟） */
    private Integer durationMin;

    /** 价格（元） */
    private BigDecimal price;

    private String description;

    /** 是否上架 0下架1上架 */
    private Integer enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
