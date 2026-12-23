package com.anmo.user.payment;

import com.anmo.user.entity.Order;
import com.anmo.user.entity.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Mock 支付渠道：不触达外部系统，返回模拟拉起参数；
 * 支付结果由 auto-callback 或 /payments/mock-callback 驱动。
 */
@Slf4j
@Service
public class MockPayChannel implements PayChannel {

    @Override
    public String channel() {
        return "mock";
    }

    @Override
    public Map<String, Object> createPayment(Payment payment, Order order) {
        log.info("[MOCK PAY] create payment={} order={} amount={}",
                payment.getPaymentNo(), order.getOrderNo(), payment.getAmount());
        return Map.of(
                "channel", "MOCK",
                "paymentNo", payment.getPaymentNo(),
                "mockPayUrl", "/api/v1/payments/mock-callback?paymentNo=" + payment.getPaymentNo(),
                "tips", "一期 Mock 渠道：调用 mockPayUrl 模拟支付成功回调"
        );
    }
}
