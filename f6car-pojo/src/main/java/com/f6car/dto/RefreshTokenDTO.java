package com.f6car.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 刷新令牌请求参数
 * <p>
 * 用于 /user/refresh 和 /user/logout 接口：
 * - refresh：用旧的 refresh token 换取新的 access token 和新的 refresh token
 * - logout：吊销当前 refresh token，使其无法再换取 access token
 * </p>
 */
@Data
@Schema(description = "刷新令牌请求参数")
public class RefreshTokenDTO {

    @NotBlank(message = "refreshToken 不能为空")
    @Schema(description = "refresh token")
    private String refreshToken;
}
