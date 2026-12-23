package com.anmo.user.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;

/**
 * JWT 鉴权过滤器：解析 Authorization Bearer token 并填充 {@link LoginUserHolder}。
 * <p>
 * 未登录访问受保护接口返回 401 统一 JSON；标注 {@link NoAuth} 的接口跳过校验。
 */
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Long userId = resolveUserId(request);
        if (userId == null && isProtected(request)) {
            writeUnauthorized(response);
            return;
        }
        try {
            if (userId != null) {
                LoginUserHolder.set(userId);
            }
            chain.doFilter(request, response);
        } finally {
            LoginUserHolder.clear();
        }
    }

    private Long resolveUserId(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return tokenProvider.parseUserId(header.substring(7).trim());
        }
        return null;
    }

    /**
     * 借助 Spring MVC 已解析的 handler 属性判断目标是否受保护。
     * 非 HandlerMethod（静态资源、错误页等）一律放行。
     */
    private boolean isProtected(HttpServletRequest request) {
        Object handler = request.getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE);
        if (!(handler instanceof HandlerMethod hm)) {
            return false;
        }
        return hm.getMethodAnnotation(NoAuth.class) == null
                && !hm.getBeanType().isAnnotationPresent(NoAuth.class);
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":40100,\"message\":\"请先登录\",\"data\":null}");
    }
}
