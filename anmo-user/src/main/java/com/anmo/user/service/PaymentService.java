package com.anmo.user.service;

import com.anmo.user.vo.PaymentVO;

/**
 * 支付编排：创建支付单、渠道预下单、Mock 回调入口。
 */
public interface PaymentService {

    /** 发起支付：要求订单处于 PENDING_PAYMENT */
    PaymentVO pay(Long userId, Long orderId);

    /** Mock 渠道支付成功回调（auto-callback 关闭时手动调用） */
    void mockCallback(String paymentNo);
}
