package com.anmo.massagist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 往约复刻 - 技师端服务入口（一期仅骨架）。
 * <p>
 * 规划（二期）：入驻四步流程（实名认证/个人信息/证件上传/合同签约）、
 * 接单（待处理/进行中/已完成/已关闭/售后）、在线状态、可约时段维护、
 * 作品发布、钱包收益与提现。
 */
@SpringBootApplication
public class MassagistApplication {

    public static void main(String[] args) {
        SpringApplication.run(MassagistApplication.class, args);
    }
}
