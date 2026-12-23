package com.anmo.user.service;

import com.anmo.user.common.PageResult;
import com.anmo.user.dto.CreateReviewRequest;
import com.anmo.user.vo.ReviewVO;

/**
 * 评价服务。
 */
public interface ReviewService {

    /** 仅 COMPLETED 订单可评价；提交后回写技师评分聚合并流转订单为 REVIEWED */
    ReviewVO create(Long userId, Long orderId, CreateReviewRequest request);

    /** 技师评价列表（最新优先） */
    PageResult<ReviewVO> listByTechnician(Long technicianId, long pageNum, long pageSize);
}
