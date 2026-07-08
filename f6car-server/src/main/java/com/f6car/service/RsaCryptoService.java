package com.f6car.service;

/**
 * RSA 加解密服务
 * <p>
 * 用于登录接口：前端使用公钥加密密码，后端使用私钥解密后做 MD5 比对。
 * </p>
 */
public interface RsaCryptoService {

    /**
     * 获取 RSA 公钥（PEM 格式），供前端加密使用
     */
    String getPublicKeyPem();

    /**
     * 使用 RSA 私钥解密 Base64 编码的密文
     *
     * @param base64Ciphertext Base64 编码的密文
     * @return 解密后的明文
     */
    String decrypt(String base64Ciphertext);
}
