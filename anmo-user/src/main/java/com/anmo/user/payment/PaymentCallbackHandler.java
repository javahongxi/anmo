package com.anmo.user.payment;

import com.anmo.user.common.BizException;
import com.anmo.user.common.enums.PaymentStatus;
import com.anmo.user.entity.Payment;
import com.anmo.user.mapper.PaymentMapper;
import com.anmo.user.service.OrderService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 支付回调处理：更新支付单并驱动订单状态机，幂等可重复调用。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCallbackHandler {

    private final PaymentMapper paymentMapper;
    private final OrderService orderService;

    /**
     * 渠道支付成功通知。重复回调幂等忽略。
     */
    @Transactional
    public void handleSuccess(String paymentNo, String tradeNo) {
        Payment payment = paymentMapper.selectOne(Wrappers.<Payment>lambdaQuery()
                .eq(Payment::getPaymentNo, paymentNo));
        if (payment == null) {
            throw BizException.notFound("支付单不存在");
        }
        if (PaymentStatus.SUCCESS.name().equals(payment.getStatus())) {
            log.info("duplicate payment callback ignored: {}", paymentNo);
            return;
        }
        if (!PaymentStatus.INIT.name().equals(payment.getStatus())) {
            throw BizException.badRequest("支付单状态非法: " + payment.getStatus());
        }

        Payment update = new Payment();
        update.setId(payment.getId());
        update.setStatus(PaymentStatus.SUCCESS.name());
        update.setTradeNo(tradeNo);
        update.setCallbackAt(LocalDateTime.now());
        paymentMapper.updateById(update);

        // 驱动订单状态机 PENDING_PAYMENT -> PAID（内部幂等）
        orderService.markPaid(payment.getOrderId());
    }
}
