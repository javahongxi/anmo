package com.anmo.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户地址（服务上门地址）。
 */
@Data
@TableName("t_address")
public class Address {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String phone;

    /** 区域/小区 */
    private String region;

    /** 详细地址 */
    private String detail;

    private BigDecimal lat;

    private BigDecimal lng;

    /** 是否默认地址 0否1是 */
    private Integer isDefault;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
