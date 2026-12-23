package com.anmo.user.service.impl;

import com.anmo.user.common.BizException;
import com.anmo.user.common.enums.OrderStatus;
import com.anmo.user.common.enums.PaymentStatus;
import com.anmo.user.config.AnmoProperties;
import com.anmo.user.entity.Order;
import com.anmo.user.entity.Payment;
import com.anmo.user.mapper.OrderMapper;
import com.anmo.user.mapper.PaymentMapper;
import com.anmo.user.payment.PayChannel;
import com.anmo.user.payment.PaymentCallbackHandler;
import com.anmo.user.service.PaymentService;
import com.anmo.user.vo.PaymentVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final DateTimeFormatter PAY_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final List<PayChannel> channels;
    private final PaymentCallbackHandler callbackHandler;
    private final AnmoProperties properties;

    @Override
    @Transactional
    public PaymentVO pay(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权访问该订单");
        }
        if (!OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw BizException.badRequest("订单不处于待支付状态");
        }

        // 已有 INIT 支付单则复用，避免重复点击堆积
        Payment payment = paymentMapper.selectOne(Wrappers.<Payment>lambdaQuery()
                .eq(Payment::getOrderId, orderId)
                .eq(Payment::getStatus, PaymentStatus.INIT.name())
                .orderByDesc(Payment::getId)
                .last("LIMIT 1"));
        if (payment == null) {
            payment = new Payment();
            payment.setPaymentNo(generatePaymentNo());
            payment.setOrderId(orderId);
            payment.setChannel(properties.getPayment().getChannel().toUpperCase());
            payment.setAmount(order.getAmount());
            payment.setStatus(PaymentStatus.INIT.name());
            paymentMapper.insert(payment);
        }

        Map<String, Object> payParams = resolveChannel().createPayment(payment, order);

        if (properties.getPayment().isAutoCallback()) {
            // Mock 渠道：立即模拟渠道异步支付成功
            callbackHandler.handleSuccess(payment.getPaymentNo(), "MOCK-" + payment.getPaymentNo());
        }

        Payment latest = paymentMapper.selectById(payment.getId());
        PaymentVO vo = new PaymentVO();
        vo.setPaymentNo(latest.getPaymentNo());
        vo.setChannel(latest.getChannel());
        vo.setAmount(latest.getAmount());
        vo.setStatus(latest.getStatus());
        vo.setPayParams(payParams);
        return vo;
    }

    @Override
    public void mockCallback(String paymentNo) {
        callbackHandler.handleSuccess(paymentNo, "MOCK-" + paymentNo);
    }

    private PayChannel resolveChannel() {
        String wanted = properties.getPayment().getChannel();
        return channels.stream()
                .filter(c -> c.channel().equalsIgnoreCase(wanted))
                .findFirst()
                .orElseThrow(() -> BizException.badRequest("未配置的支付渠道: " + wanted));
    }

    private String generatePaymentNo() {
        return "P" + LocalDateTime.now().format(PAY_NO_FORMAT)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }
}
