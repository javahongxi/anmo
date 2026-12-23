package com.anmo.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 往约复刻一期 - 用户端服务入口。
 * <p>
 * 覆盖：LBS 附近技师、技师在线/可约时段、订单状态机、Mock 支付、评价评分。
 */
@SpringBootApplication
@MapperScan("com.anmo.user.mapper")
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
