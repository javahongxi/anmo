package com.anmo.user.vo;

import lombok.Data;

/**
 * 当前登录用户信息。
 */
@Data
public class UserInfoVO {

    private Long id;
    private String phone;
    private String nickname;
    private String avatar;
}
