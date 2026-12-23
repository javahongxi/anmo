package com.anmo.user.service;

import com.anmo.user.vo.LoginVO;

/**
 * 认证服务。
 */
public interface AuthService {

    /**
     * 手机号 + 验证码登录，用户不存在则自动注册。
     */
    LoginVO login(String phone, String code);
}
