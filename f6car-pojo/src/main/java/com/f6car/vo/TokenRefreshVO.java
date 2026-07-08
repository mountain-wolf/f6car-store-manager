package com.f6car.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 刷新令牌返回结果
 * <p>
 * 调用 /user/refresh 成功后返回新的双 Token。
 * 每次刷新都会执行 refresh token 轮换：旧的 refresh token 失效，新的 refresh token 重新写入 Redis，
 * 降低 token 被盗后长期有效的风险。
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "刷新令牌返回结果")
public class TokenRefreshVO implements Serializable {

    @Schema(description = "新的 access token")
    private String accessToken;

    @Schema(description = "新的 refresh token（已轮换）")
    private String refreshToken;

    @Schema(description = "access token 有效期（秒）")
    private Long expiresIn;
}
