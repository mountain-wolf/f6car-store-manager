package com.f6car.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@Schema(description = "店长登录时传递的数据模型")
public class ShopkeeperLoginDTO implements Serializable {

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @Schema(description = "密码")
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "RSA 公钥版本号，用于后端选择对应私钥解密")
    @NotBlank(message = "密钥版本号不能为空")
    private String keyVersion;

    @Schema(description = "设备 ID，前端生成并持久化，用于按设备粒度控制 token 失效")
    @NotBlank(message = "设备 ID 不能为空")
    private String deviceId;

}
