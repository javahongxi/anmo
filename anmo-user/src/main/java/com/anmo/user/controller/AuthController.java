package com.anmo.user.controller;

import com.anmo.user.common.Result;
import com.anmo.user.dto.LoginRequest;
import com.anmo.user.dto.SmsCodeRequest;
import com.anmo.user.security.NoAuth;
import com.anmo.user.service.AuthService;
import com.anmo.user.service.SmsCodeService;
import com.anmo.user.vo.LoginVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证：Mock 验证码发送 + 手机号登录（未注册自动注册）。
 */
@NoAuth
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证")
public class AuthController {

    private final SmsCodeService smsCodeService;
    private final AuthService authService;

    @PostMapping("/sms-code")
    public Result<Void> sendCode(@Valid @RequestBody SmsCodeRequest request) {
        smsCodeService.send(request.getPhone());
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request.getPhone(), request.getCode()));
    }
}
