package com.f6car.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * RSA 公钥返回对象
 * <p>
 * 前端获取公钥时同时拿到密钥版本号，登录时需将该版本号传回后端，
 * 后端根据版本号找到对应的私钥进行解密。
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "RSA公钥返回对象")
public class RsaPublicKeyVO implements Serializable {

    @Schema(description = "密钥版本号，用于标识当前公钥对应哪一对密钥")
    private String keyVersion;

    @Schema(description = "PEM 格式公钥")
    private String publicKeyPem;
}
