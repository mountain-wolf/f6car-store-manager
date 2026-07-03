package com.f6car.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "店长登录时传递的数据模型")
public class ShopkeeperLoginDTO implements Serializable {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "密码")
    private String password;

}
