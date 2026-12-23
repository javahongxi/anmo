package com.anmo.user.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 发起支付结果。
 */
@Data
public class PaymentVO {

    private String paymentNo;
    /** MOCK / WECHAT / ALIPAY */
    private String channel;
    private BigDecimal amount;
    /** INIT / SUCCESS / FAILED */
    private String status;
    /** 渠道拉起参数（Mock 渠道为模拟信息） */
    private Map<String, Object> payParams;
}
