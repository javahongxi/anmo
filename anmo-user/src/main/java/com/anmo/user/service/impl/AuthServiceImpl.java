package com.anmo.user.service.impl;

import com.anmo.user.entity.User;
import com.anmo.user.mapper.UserMapper;
import com.anmo.user.security.JwtTokenProvider;
import com.anmo.user.service.AuthService;
import com.anmo.user.service.SmsCodeService;
import com.anmo.user.vo.LoginVO;
import com.anmo.user.vo.UserInfoVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final SmsCodeService smsCodeService;
    private final JwtTokenProvider tokenProvider;

    @Override
    public LoginVO login(String phone, String code) {
        smsCodeService.verify(phone, code);

        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getPhone, phone));
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(phone.length() - 4));
            try {
                userMapper.insert(user);
            } catch (DuplicateKeyException e) {
                // 并发注册撞唯一键，回查
                user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getPhone, phone));
            }
        }

        UserInfoVO info = new UserInfoVO();
        info.setId(user.getId());
        info.setPhone(user.getPhone());
        info.setNickname(user.getNickname());
        info.setAvatar(user.getAvatar());
        return new LoginVO(tokenProvider.createToken(user.getId(), user.getPhone()), info);
    }
}
