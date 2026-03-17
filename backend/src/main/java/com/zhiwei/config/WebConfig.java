package com.zhiwei.config;

import com.zhiwei.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins("*").allowedMethods("*").allowedHeaders("*");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/upload/file/**",
                        "/api/product/list",
                        "/api/product/detail/**",
                        "/api/category/list",
                        "/api/brand/list",
                        "/api/article/list",
                        "/api/article/detail/**",
                        "/api/ad/list",
                        "/api/diy/templates",
                        "/api/diy/products",
                        "/api/diy/summary",
                        "/api/comment/list",
                        "/api/chat/reply"
                );
    }
}
