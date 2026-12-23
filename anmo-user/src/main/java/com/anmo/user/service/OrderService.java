package com.anmo.user.service;

import com.anmo.user.common.PageResult;
import com.anmo.user.dto.CreateOrderRequest;
import com.anmo.user.vo.OrderVO;

/**
 * 订单服务：状态机流转集中在此，非法迁移与并发冲突一律拦截。
 */
public interface OrderService {

    /** 下单：校验服务归属与时段可用，原子预占时段，生成 PENDING_PAYMENT 订单 */
    OrderVO create(Long userId, CreateOrderRequest request);

    OrderVO get(Long userId, Long orderId);

    /** status 为空查全部 */
    PageResult<OrderVO> list(Long userId, String status, long pageNum, long pageSize);

    /** PENDING_PAYMENT -> CANCELLED，释放预占时段 */
    void cancel(Long userId, Long orderId);

    /** PAID -> COMPLETED（一期模拟技师端完成服务） */
    void complete(Long userId, Long orderId);

    /** PENDING_PAYMENT -> PAID，支付成功回调驱动，幂等 */
    void markPaid(Long orderId);

    /** COMPLETED -> REVIEWED，评价提交后驱动 */
    void markReviewed(Long orderId);
}
