package com.anmo.user.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 附近技师查询参数。
 */
@Data
public class NearbyQuery {

    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90", message = "纬度取值非法")
    @DecimalMax(value = "90", message = "纬度取值非法")
    private BigDecimal lat;

    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180", message = "经度取值非法")
    @DecimalMax(value = "180", message = "经度取值非法")
    private BigDecimal lng;

    /** 检索半径（米），默认 5km */
    private Double radius = 5000.0;

    /** 性别过滤 1女 2男，null 不限 */
    private Integer gender;

    /** 仅看严格在线（ONLINE），默认 false（ONLINE+BUSY 都展示） */
    private Boolean onlineOnly = false;

    private long pageNum = 1;

    private long pageSize = 20;
}
