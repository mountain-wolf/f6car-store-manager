package com.f6car.config;

import com.f6car.intercept.JwtTokenShopkeeperInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

/**
 * Web MVC 配置：注册 JWT 拦截器
 */
@Configuration
@Slf4j
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired
    private JwtTokenShopkeeperInterceptor jwtTokenShopkeeperInterceptor;

    /**
     * 注册拦截器
     */
    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册JWT拦截器...");
        registry.addInterceptor(jwtTokenShopkeeperInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 登录相关接口不需要 access token 鉴权
                        "/user/login",      // 登录：此时用户还未获得 token
                        "/user/logout",     // 退出：使用 refresh token 鉴权，不依赖 access token
                        "/user/refresh",    // 刷新：使用 refresh token 换取新的 access token
                        "/user/public-key", // 公钥：登录前用于加密密码
                        // Swagger / 静态资源 / 错误页放行
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/doc.html",
                        "/webjars/**",
                        "/error"
                );
    }

    /**
     * 静态资源映射
     */
    @Override
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
}
