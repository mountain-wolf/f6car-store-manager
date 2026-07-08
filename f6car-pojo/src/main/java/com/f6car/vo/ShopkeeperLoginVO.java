package com.f6car.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/**
 * 店长登录返回的数据格式
 * <p>
 * 双 Token 机制：登录成功后同时返回短期的 access token 和长期的 refresh token。
 * access token 用于日常请求鉴权；refresh token 用于 access token 过期后换取新的 token。
 * </p>
 */
@Schema(description = "店长登录返回的数据格式")
public class ShopkeeperLoginVO implements Serializable {

    @Schema(description = "主键值")
    private Long id;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "access token（访问令牌）")
    private String accessToken;

    @Schema(description = "refresh token（刷新令牌）")
    private String refreshToken;

    @Schema(description = "access token 有效期（秒）")
    private Long expiresIn;

}