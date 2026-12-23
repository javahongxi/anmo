package com.anmo.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 技师（供给方，一期数据由种子脚本灌入）。
 */
@Data
@TableName("t_technician")
public class Technician {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** 1女 2男 */
    private Integer gender;

    /** 年龄标签，如 24岁 / 95后 */
    private String ageTag;

    private String avatar;

    private String intro;

    /** ONLINE / OFFLINE / BUSY，见 OnlineStatus */
    private String onlineStatus;

    /** 常驻坐标 */
    private BigDecimal lat;

    private BigDecimal lng;

    /** 评分总和 * 100（避免浮点误差） */
    private Integer ratingSum;

    private Integer reviewCount;

    /** 数据库生成列，只读不写 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private BigDecimal ratingAvg;

    /** 累计接单数 */
    private Integer orderCount;

    /** 服务半径 km */
    private BigDecimal serviceRadiusKm;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
