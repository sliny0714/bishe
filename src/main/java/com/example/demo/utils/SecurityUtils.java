package com.example.demo.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SecurityUtils {

    public static Long getUserId() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            return null;
        }
        if (userId instanceof Long) {
            return (Long) userId;
        }
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        if (userId instanceof String) {
            try {
                return Long.parseLong((String) userId);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    public static String getRole() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        Object role = request.getAttribute("role");
        return role != null ? role.toString() : null;
    }

    public static boolean isAdmin() {
        String role = getRole();
        return "ADMIN".equals(role);
    }

    public static boolean isUser() {
        String role = getRole();
        return "USER".equals(role);
    }

    public static Long getCurrentUserIdFromRequest() {
        return getUserId();
    }

    public static boolean hasRole(String role) {
        String currentRole = getRole();
        return role != null && role.equals(currentRole);
    }

    private static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}