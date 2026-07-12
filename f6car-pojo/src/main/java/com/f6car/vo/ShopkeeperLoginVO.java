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
 * 单 Token 机制：登录成功后返回一个 token，有效期 1 天。
 * token 通过 body 返回，前端请求接口时携带在请求头中。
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

    @Schema(description = "访问令牌（JWT）")
    private String token;

    @Schema(description = "token 有效期（秒）")
    private Long expiresIn;

}