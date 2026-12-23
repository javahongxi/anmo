package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 附近技师查询行：技师摘要 + 直线距离（米）。
 */
@Data
public class NearbyRow {

    private Long id;
    private String name;
    private Integer gender;
    private String ageTag;
    private String avatar;
    /** ONLINE / BUSY */
    private String onlineStatus;
    private BigDecimal ratingAvg;
    private Integer reviewCount;
    private Integer orderCount;
    /** 距用户直线距离（米） */
    private Long distanceMeters;
}
