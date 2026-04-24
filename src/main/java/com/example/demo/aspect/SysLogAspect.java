package com.example.demo.aspect;

import com.alibaba.fastjson2.JSON;
import com.example.demo.entity.SysOperLog;
import com.example.demo.entity.User;
import com.example.demo.mapper.SysOperLogMapper;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class SysLogAspect {

    @Autowired
    private SysOperLogMapper operLogMapper;

    @Autowired
    private UserService userService;

    @Pointcut("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public void logPointcut() {}

    @AfterReturning(pointcut = "logPointcut()", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Object result) {
        try {
            saveLog(joinPoint, result, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterThrowing(pointcut = "logPointcut()", throwing = "exception")
    public void afterThrowing(JoinPoint joinPoint, Throwable exception) {
        try {
            saveLog(joinPoint, null, exception);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

// 通过从请求获取当前登录的用户ID并填充用户的操作名字
private void saveLog(JoinPoint joinPoint, Object result, Throwable exception) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        SysOperLog log = new SysOperLog();
        log.setCreateTime(LocalDateTime.now());

        // 获取当前登录用户的ID和操作人姓名
        Long userId = getUserIdFromRequest(request, joinPoint);
        if (userId != null) {
            User user = userService.getById(userId);  // 获取用户信息
            if (user != null) {
                log.setOperName(user.getRealName() != null ? user.getRealName() : "未知用户");
            } else {
                log.setOperName("未知用户");
            }
        }

    // 设置操作的其他信息
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();

    String className = joinPoint.getTarget().getClass().getSimpleName();
    String methodName = method.getName();
    log.setMethod(className + "." + methodName);

    log.setRequestMethod(request.getMethod());
    log.setOperUrl(request.getRequestURI());
    log.setOperIp(getClientIp(request));

    // 处理参数
    Object[] args = joinPoint.getArgs();
    if (args != null && args.length > 0) {
        StringBuilder params = new StringBuilder();
        for (Object arg : args) {
            if (arg != null && !(arg instanceof HttpServletRequest) && !(arg instanceof MultipartFile)) {
                try {
                    params.append(JSON.toJSONString(arg)).append(";");
                } catch (Exception e) {
                    params.append(arg.toString()).append(";");
                }
            }
        }
        String paramStr = params.toString();
        log.setOperParam(paramStr.length() > 2000 ? paramStr.substring(0, 2000) : paramStr);
    }

    if (exception != null) {
        log.setStatus(1);
        log.setJsonResult("Exception: " + exception.getMessage());
    } else {
        log.setStatus(0);
        if (result != null) {
            String resultStr = JSON.toJSONString(result);
            log.setJsonResult(resultStr.length() > 2000 ? resultStr.substring(0, 2000) : resultStr);
        }
    }

    log.setTitle(className + " - " + getOperationType(methodName, request.getMethod()));
    log.setBusinessType(getBusinessType(methodName, request.getMethod()));

    operLogMapper.insert(log);
}

// 获取当前用户ID
private Long getUserIdFromRequest(HttpServletRequest request, JoinPoint joinPoint) {
    // 1. 从请求头中获取 X-User-Id
    String userIdStr = request.getHeader("X-User-Id");
    if (userIdStr != null && !userIdStr.isEmpty()) {
        try {
            return Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            // 如果格式不对，继续尝试其他方式
        }
    }

    // 2. 从 request 的参数中获取 userId
    userIdStr = request.getParameter("userId");
    if (userIdStr != null && !userIdStr.isEmpty()) {
        try {
            return Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            // 如果格式不对，继续尝试其他方式
        }
    }

    // 3. 从方法参数中获取 userId
    Object[] args = joinPoint.getArgs();
    if (args != null) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        for (int i = 0; i < parameterNames.length; i++) {
            if ("userId".equals(parameterNames[i]) && args[i] instanceof Long) {
                return (Long) args[i];
            } else if ("userId".equals(parameterNames[i]) && args[i] instanceof String) {
                try {
                    return Long.parseLong((String) args[i]);
                } catch (NumberFormatException e) {
                    // 格式错误，继续
                }
            }
        }
    }

    // 4. 这里也可以根据 Session 或 SecurityContext 获取当前登录的用户ID
    Object currentUserId = request.getAttribute("currentUserId");
    if (currentUserId != null) {
        try {
            return Long.parseLong(currentUserId.toString());
        } catch (NumberFormatException e) {
            // 格式错误，返回 null
        }
    }

    return null;
}


    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String getOperationType(String methodName, String requestMethod) {
        String name = methodName == null ? "" : methodName.toLowerCase();
        String req = requestMethod == null ? "" : requestMethod.toUpperCase();

        if (name.startsWith("add") || name.startsWith("save") || name.startsWith("submit")
                || name.startsWith("create") || name.startsWith("upload") || name.startsWith("register")) {
            return "新增";
        }
        if (name.startsWith("update") || name.startsWith("edit") || name.startsWith("modify")
                || name.startsWith("set") || name.startsWith("change")) {
            return "修改";
        }
        if (name.startsWith("delete") || name.startsWith("remove") || name.startsWith("clean")) {
            return "删除";
        }
        if (name.startsWith("get") || name.startsWith("query") || name.startsWith("find")
                || name.startsWith("list") || name.startsWith("page") || name.startsWith("detail")
                || name.startsWith("search") || name.startsWith("retrieve")) {
            return "查询";
        }

        if ("GET".equals(req)) {
            return "查询";
        } else if ("POST".equals(req)) {
            return "新增";
        } else if ("PUT".equals(req)) {
            return "修改";
        } else if ("DELETE".equals(req)) {
            return "删除";
        }

        return "操作";
    }

    private int getBusinessType(String methodName, String requestMethod) {
        String name = methodName == null ? "" : methodName.toLowerCase();
        String req = requestMethod == null ? "" : requestMethod.toUpperCase();

        if (name.startsWith("add") || name.startsWith("save") || name.startsWith("submit")
                || name.startsWith("create") || name.startsWith("upload") || name.startsWith("register")) {
            return 1;
        }
        if (name.startsWith("update") || name.startsWith("edit") || name.startsWith("modify")
                || name.startsWith("set") || name.startsWith("change")) {
            return 2;
        }
        if (name.startsWith("delete") || name.startsWith("remove") || name.startsWith("clean")) {
            return 3;
        }

        if ("POST".equals(req)) {
            return 1;
        }
        if ("PUT".equals(req)) {
            return 2;
        }
        if ("DELETE".equals(req)) {
            return 3;
        }

        return 0;
    }

    private String getCurrentOperName(HttpServletRequest request) {
        Object currentUserName = request.getAttribute("currentUserName");
        if (currentUserName != null) {
            return String.valueOf(currentUserName);
        }

        Object currentUserId = request.getAttribute("currentUserId");
        if (currentUserId != null) {
            try {
                Long userId = Long.valueOf(currentUserId.toString());
                User user = userService.getById(userId);
                if (user != null) {
                    return user.getRealName();
                }
            } catch (Exception ignored) {
            }
        }

        return null;
    }
}
