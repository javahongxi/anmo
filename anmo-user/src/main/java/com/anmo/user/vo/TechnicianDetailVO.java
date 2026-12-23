package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 技师详情（个人主页）。传入用户坐标时附带距离/ETA/最早可约。
 */
@Data
public class TechnicianDetailVO {

    private Long id;
    private String name;
    private Integer gender;
    private String ageTag;
    private String avatar;
    private String intro;
    private String onlineStatus;
    private BigDecimal lat;
    private BigDecimal lng;
    private BigDecimal ratingAvg;
    private Integer reviewCount;
    private Integer orderCount;
    private BigDecimal serviceRadiusKm;

    /** 以下字段需传 lat/lng 才有值 */
    private Long distanceMeters;
    private String distanceText;
    private Integer etaMinutes;
    private LocalDateTime earliestAvailable;
}
