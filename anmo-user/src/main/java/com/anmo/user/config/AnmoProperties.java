package com.anmo.user.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * anmo.* 业务配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "anmo")
public class AnmoProperties {

    private Jwt jwt = new Jwt();
    private Sms sms = new Sms();
    private Payment payment = new Payment();
    private Eta eta = new Eta();

    @Data
    public static class Jwt {
        /** HMAC-SHA 签名密钥，长度需 >= 32 字节 */
        private String secret;
        /** token 有效期（秒），默认 7 天 */
        private long expireSeconds = 604800;
    }

    @Data
    public static class Sms {
        /** 一期 Mock 固定验证码 */
        private String mockCode = "123456";
    }

    @Data
    public static class Payment {
        /** 支付渠道：mock（一期）/ wechat / alipay */
        private String channel = "mock";
        /** true: 发起支付后立即模拟渠道异步回调 */
        private boolean autoCallback = true;
    }

    @Data
    public static class Eta {
        /** 技师上门预计到达时间估算：平均时速 km/h */
        private int avgSpeedKmh = 30;
        /** 固定准备时间（分钟） */
        private int bufferMinutes = 5;
    }
}
