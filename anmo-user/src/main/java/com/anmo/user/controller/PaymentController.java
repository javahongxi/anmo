package com.anmo.user.controller;

import com.anmo.user.common.Result;
import com.anmo.user.security.LoginUserHolder;
import com.anmo.user.security.NoAuth;
import com.anmo.user.service.PaymentService;
import com.anmo.user.vo.PaymentVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付：发起支付 + Mock 渠道回调。
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "支付")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{id}/pay")
    public Result<PaymentVO> pay(@PathVariable Long id) {
        return Result.ok(paymentService.pay(LoginUserHolder.require(), id));
    }

    /**
     * 模拟渠道异步回调（一期 Mock 专用）。
     * 真实渠道回调同样不携带用户 token，故此处免登录。
     */
    @NoAuth
    @PostMapping("/payments/mock-callback")
    public Result<Void> mockCallback(@RequestParam String paymentNo) {
        paymentService.mockCallback(paymentNo);
        return Result.ok();
    }
}
