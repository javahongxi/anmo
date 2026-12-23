package com.anmo.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 往约复刻 - 管理端服务入口（一期仅骨架）。
 * <p>
 * 规划（二期）：技师入驻审核、证件管理、订单运营、内容运营、营销配置。
 */
@SpringBootApplication
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
