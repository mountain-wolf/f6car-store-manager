package com.f6car.config;

import com.f6car.properties.JwtProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * JWT 配置校验
 * <p>
 * HS256 算法要求密钥长度至少 256 位（32 字节）。
 * 启动时校验配置，避免使用弱密钥或空密钥导致 token 可被伪造。
 * </p>
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class JwtConfig {

    private final JwtProperties jwtProperties;

    @PostConstruct
    public void checkSecretKey() {
        String secretKey = jwtProperties.getAdminSecretKey();
        if (secretKey == null || secretKey.getBytes().length < 32) {
            throw new IllegalStateException(
                    "JWT 管理员密钥长度不足 32 字节，请通过环境变量 JWT_ADMIN_SECRET_KEY 设置足够强度的密钥");
        }
        log.info("JWT 管理员密钥长度校验通过");
    }
}
