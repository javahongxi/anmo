package com.anmo.user.service;

import com.anmo.user.common.BizException;
import com.anmo.user.config.AnmoProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 一期 Mock 短信验证码：固定验证码 + 内存重发间隔限制，不真实发短信。
 * 二期接入真实短信服务商时替换本实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsCodeService {

    private static final long RESEND_INTERVAL_MS = 60_000;

    private final AnmoProperties properties;

    /** phone -> 最近发送时间戳 */
    private final Map<String, Long> lastSentAt = new ConcurrentHashMap<>();

    public void send(String phone) {
        long now = System.currentTimeMillis();
        Long last = lastSentAt.get(phone);
        if (last != null && now - last < RESEND_INTERVAL_MS) {
            throw BizException.badRequest("验证码发送过于频繁，请稍后再试");
        }
        lastSentAt.put(phone, now);
        log.info("[MOCK SMS] phone={} code={}", phone, properties.getSms().getMockCode());
    }

    public void verify(String phone, String code) {
        if (!properties.getSms().getMockCode().equals(code)) {
            throw BizException.badRequest("验证码错误");
        }
    }
}
