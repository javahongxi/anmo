package com.anmo.user.common.enums;

/**
 * 技师在线状态（一期用状态字段近似，无实时心跳）。
 */
public enum OnlineStatus {

    /** 在线可约 */
    ONLINE,
    /** 离线 */
    OFFLINE,
    /** 服务中/忙碌 */
    BUSY
}
