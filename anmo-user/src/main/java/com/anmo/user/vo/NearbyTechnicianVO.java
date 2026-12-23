package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 附近技师卡片（列表页）。
 */
@Data
public class NearbyTechnicianVO {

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

    /** 直线距离（米） */
    private Long distanceMeters;
    /** 距离展示文本，如 2.0km */
    private String distanceText;
    /** 预计到达分钟数 */
    private Integer etaMinutes;
    /** 最早可约时间，无可用时段为 null */
    private LocalDateTime earliestAvailable;
}
