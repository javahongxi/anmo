package com.anmo.user.config;

import com.anmo.user.security.JwtAuthFilter;
import com.anmo.user.security.JwtTokenProvider;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Web 配置：注册 JWT 鉴权过滤器（仅拦截 /api/*）。
 */
@Configuration
public class WebConfig {

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilter(JwtTokenProvider tokenProvider) {
        FilterRegistrationBean<JwtAuthFilter> bean = new FilterRegistrationBean<>(new JwtAuthFilter(tokenProvider));
        bean.addUrlPatterns("/api/*");
        bean.setOrder(0);
        return bean;
    }
}
