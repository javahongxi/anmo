package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户地址。
 */
@Data
public class AddressVO {

    private Long id;
    private String contactName;
    private String phone;
    private String region;
    private String detail;
    private BigDecimal lat;
    private BigDecimal lng;
    private Integer isDefault;
}
