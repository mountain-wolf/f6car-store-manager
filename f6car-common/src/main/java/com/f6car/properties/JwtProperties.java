package com.f6car.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
// 将配置文件中以 "sky.jwt" 为前缀的属性值自动绑定到当前类的对应字段上
@ConfigurationProperties(prefix = "f6car.jwt")
// Lombok 注解，自动生成 getter、setter、toString、equals 和 hashCode 方法，减少样板代码
@Data
public class JwtProperties {

    /**
     * 管理端员工生成jwt令牌相关配置
     * <p>
     * 采用双 Token 机制：
     * - access token：短期有效，用于日常接口鉴权，建议 15 分钟左右
     * - refresh token：长期有效，存储于 Redis，用于 access token 过期后无感续期
     * </p>
     */
    private String adminSecretKey;
    /** access token 有效期（毫秒），默认 15 分钟 */
    private long adminTtl = 900000L;
    /** refresh token 有效期（毫秒），默认 7 天 */
    private long adminRefreshTtl = 604800000L;
    /** 请求头中携带 token 的字段名 */
    private String adminTokenName;

    /**
     * 用户端微信用户生成jwt令牌相关配置
     */
    private String userSecretKey;
    private long userTtl;
    private String userTokenName;

}
