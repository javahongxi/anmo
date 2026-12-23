package com.anmo.user.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增地址请求。
 */
@Data
public class AddressRequest {

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    /** 区域/小区 */
    private String region;

    @NotBlank(message = "详细地址不能为空")
    private String detail;

    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90", message = "纬度取值非法")
    @DecimalMax(value = "90", message = "纬度取值非法")
    private BigDecimal lat;

    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180", message = "经度取值非法")
    @DecimalMax(value = "180", message = "经度取值非法")
    private BigDecimal lng;

    /** 是否设为默认地址 */
    private Boolean isDefault;
}
