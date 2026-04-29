package com.example.demo.config;

import com.example.demo.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 处理OPTIONS预检请求，直接通过
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        // 从请求头获取token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("缺少或无效的Authorization头");
            return false;
        }

        // 提取token（去掉"Bearer "前缀）
        String token = authHeader.substring(7);

        try {
            // 验证token
            if (jwtUtils.isTokenExpired(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("token已过期");
                return false;
            }

            // 将用户ID存储到请求中，供后续控制器使用
            Long userId = jwtUtils.getUserIdFromToken(token);
            request.setAttribute("userId", userId);

            // 将用户角色存储到请求中，供后续控制器使用
            String role = jwtUtils.getRoleFromToken(token);
            request.setAttribute("role", role);

            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("无效的token");
            return false;
        }
    }
}