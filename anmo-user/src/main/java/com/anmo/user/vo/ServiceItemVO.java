package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 服务项目/套餐。
 */
@Data
public class ServiceItemVO {

    private Long id;
    private Long technicianId;
    private String title;
    private Integer durationMin;
    private BigDecimal price;
    private String description;
}
