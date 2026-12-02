package org.example.config;

import org.example.interceptor.TokenInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final TokenInterceptor tokenInterceptor;

    public WebConfig(TokenInterceptor tokenInterceptor) {
        this.tokenInterceptor = tokenInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**") //需要拦截哪些资源
                .excludePathPatterns(   //不需要拦截哪些资源
                        "/login",
                        "/error",
                        "/favicon.ico",
                        "/*.html",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                );
    }
}
