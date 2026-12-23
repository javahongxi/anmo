package com.anmo.user.controller;

import com.anmo.user.common.PageResult;
import com.anmo.user.common.Result;
import com.anmo.user.dto.CreateReviewRequest;
import com.anmo.user.security.LoginUserHolder;
import com.anmo.user.security.NoAuth;
import com.anmo.user.service.ReviewService;
import com.anmo.user.vo.ReviewVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 评价：订单完成后提交评价 / 查看技师评价列表。
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "评价")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/orders/{id}/review")
    public Result<ReviewVO> create(@PathVariable Long id, @Valid @RequestBody CreateReviewRequest request) {
        return Result.ok(reviewService.create(LoginUserHolder.require(), id, request));
    }

    @NoAuth
    @GetMapping("/technicians/{id}/reviews")
    public Result<PageResult<ReviewVO>> listByTechnician(@PathVariable Long id,
                                                         @RequestParam(defaultValue = "1") long pageNum,
                                                         @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(reviewService.listByTechnician(id, pageNum, pageSize));
    }
}
