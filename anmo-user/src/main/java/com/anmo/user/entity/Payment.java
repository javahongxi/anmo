package com.anmo.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付单。
 */
@Data
@TableName("t_payment")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 支付单号（商户侧） */
    private String paymentNo;

    private Long orderId;

    /** MOCK / WECHAT / ALIPAY */
    private String channel;

    private BigDecimal amount;

    /** INIT / SUCCESS / FAILED，见 PaymentStatus */
    private String status;

    /** 渠道交易号 */
    private String tradeNo;

    private LocalDateTime callbackAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
