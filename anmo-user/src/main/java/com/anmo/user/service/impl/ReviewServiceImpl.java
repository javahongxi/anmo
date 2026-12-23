package com.anmo.user.service.impl;

import com.anmo.user.common.BizException;
import com.anmo.user.common.PageResult;
import com.anmo.user.common.enums.OrderStatus;
import com.anmo.user.dto.CreateReviewRequest;
import com.anmo.user.entity.Order;
import com.anmo.user.entity.Review;
import com.anmo.user.entity.Technician;
import com.anmo.user.entity.User;
import com.anmo.user.mapper.OrderMapper;
import com.anmo.user.mapper.ReviewMapper;
import com.anmo.user.mapper.TechnicianMapper;
import com.anmo.user.mapper.UserMapper;
import com.anmo.user.service.OrderService;
import com.anmo.user.service.ReviewService;
import com.anmo.user.vo.ReviewVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final TechnicianMapper technicianMapper;
    private final OrderService orderService;

    @Override
    @Transactional
    public ReviewVO create(Long userId, Long orderId, CreateReviewRequest request) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权访问该订单");
        }
        if (OrderStatus.valueOf(order.getStatus()) != OrderStatus.COMPLETED) {
            throw BizException.badRequest("仅已完成的订单可评价");
        }
        long exists = reviewMapper.selectCount(Wrappers.<Review>lambdaQuery().eq(Review::getOrderId, orderId));
        if (exists > 0) {
            throw BizException.badRequest("该订单已评价");
        }

        Review review = new Review();
        review.setOrderId(orderId);
        review.setUserId(userId);
        review.setTechnicianId(order.getTechnicianId());
        review.setStar(request.getStar());
        review.setContent(request.getContent() == null ? "" : request.getContent());
        reviewMapper.insert(review);

        // 回写技师评分聚合（rating_avg 为数据库生成列，自动派生）
        technicianMapper.update(null, Wrappers.<Technician>lambdaUpdate()
                .setSql("rating_sum = rating_sum + " + request.getStar() * 100)
                .setSql("review_count = review_count + 1")
                .eq(Technician::getId, order.getTechnicianId()));

        // COMPLETED -> REVIEWED
        orderService.markReviewed(orderId);

        User user = userMapper.selectById(userId);
        return toVO(review, user == null ? "" : user.getNickname());
    }

    @Override
    public PageResult<ReviewVO> listByTechnician(Long technicianId, long pageNum, long pageSize) {
        IPage<Review> page = reviewMapper.selectPage(new Page<>(pageNum, pageSize),
                Wrappers.<Review>lambdaQuery()
                        .eq(Review::getTechnicianId, technicianId)
                        .orderByDesc(Review::getId));
        List<Long> userIds = page.getRecords().stream().map(Review::getUserId).distinct().toList();
        Map<Long, String> nicknames = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname));
        return PageResult.of(page, review -> toVO(review, nicknames.get(review.getUserId())));
    }

    private ReviewVO toVO(Review review, String userNickname) {
        ReviewVO vo = new ReviewVO();
        BeanUtils.copyProperties(review, vo);
        vo.setUserNickname(userNickname);
        return vo;
    }
}
