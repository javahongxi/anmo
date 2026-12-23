package com.anmo.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价展示。
 */
@Data
public class ReviewVO {

    private Long id;
    private Long orderId;
    private Long technicianId;
    private Integer star;
    private String content;
    /** 匿名展示可后续脱敏 */
    private String userNickname;
    private LocalDateTime createdAt;
}
