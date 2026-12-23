package com.anmo.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 下单请求：技师 + 服务 + 时段 + 地址。
 */
@Data
public class CreateOrderRequest {

    @NotNull(message = "技师不能为空")
    private Long technicianId;

    @NotNull(message = "服务项目不能为空")
    private Long serviceId;

    /** 指定可约时段 id；为空则自动预约该技师最早可用时段 */
    private Long slotId;

    @NotNull(message = "服务地址不能为空")
    private Long addressId;
}
