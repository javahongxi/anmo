package com.anmo.user.controller;

import com.anmo.user.common.PageResult;
import com.anmo.user.common.Result;
import com.anmo.user.dto.CreateOrderRequest;
import com.anmo.user.security.LoginUserHolder;
import com.anmo.user.service.OrderService;
import com.anmo.user.vo.OrderVO;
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
 * 订单：下单 / 查询 / 取消 / 完成（一期调试用）。
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "订单")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody CreateOrderRequest request) {
        return Result.ok(orderService.create(LoginUserHolder.require(), request));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> get(@PathVariable Long id) {
        return Result.ok(orderService.get(LoginUserHolder.require(), id));
    }

    /** status 可选：PENDING_PAYMENT / PAID / COMPLETED / REVIEWED / CANCELLED */
    @GetMapping
    public Result<PageResult<OrderVO>> list(@RequestParam(required = false) String status,
                                            @RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(orderService.list(LoginUserHolder.require(), status, pageNum, pageSize));
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(LoginUserHolder.require(), id);
        return Result.ok();
    }

    /** 一期无技师端，该接口模拟技师完成服务（PAID -> COMPLETED） */
    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.complete(LoginUserHolder.require(), id);
        return Result.ok();
    }
}
