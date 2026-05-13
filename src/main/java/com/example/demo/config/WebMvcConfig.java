package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 拦截所有请求，排除登录、注册、静态资源、文档、支付等
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/login",
                        "/user/register",
                        "/static/**",  // 静态资源目录
                        "/uploads/**",  // 上传文件目录
                        "/pay/**",  // 支付相关接口
                        "/document/**",  // 开放知识库接口
                        "/supplier/test/upload",  // 开放上传测试接口
                        "/supplier/add",  // 开放新增供应商接口
                        "/supplier/update",  // 开放编辑供应商接口
                        "/supplier/order/callback",  // 开放支付宝回调接口
                        "/supplier/order/alipay/form",  // 开放支付表单接口
                        "/supplier/order/mock/pay",  // 开放模拟支付接口
                        "/supplier/performance/my",  // 开放用户当前绩效接口
                        "/supplier/performance/my/history",  // 开放用户历史绩效接口
                        "/favicon.ico",  // 网站图标
                        "/*.jpg",  // 直接访问根路径下的jpg图片
                        "/*.png",  // 直接访问根路径下的png图片
                        "/*.jpeg",  // 直接访问根路径下的jpeg图片
                        "/*.gif",  // 直接访问根路径下的gif图片
                        "/*.pdf"  // 直接访问根路径下的pdf文件
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
        
        // 映射静态资源目录
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
        
        // 映射根路径下的图片和文件（支持直接访问）
        registry.addResourceHandler("/*.jpg", "/*.png", "/*.jpeg", "/*.gif", "/*.pdf")
                .addResourceLocations("file:./uploads/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}