package com.anmo.user.payment;

import com.anmo.user.entity.Order;
import com.anmo.user.entity.Payment;

import java.util.Map;

/**
 * 支付渠道抽象：一期仅 Mock 实现，二期接入微信/支付宝时新增实现类，
 * 通过 anmo.payment.channel 配置切换，业务层不感知具体渠道。
 */
public interface PayChannel {

    /** 渠道标识：mock / wechat / alipay */
    String channel();

    /**
     * 渠道预下单，返回前端拉起支付所需参数。
     */
    Map<String, Object> createPayment(Payment payment, Order order);
}
