package com.f6car.service;

import com.f6car.vo.RsaPublicKeyVO;

/**
 * RSA 加解密服务
 * <p>
 * 用于登录接口：前端使用公钥加密密码，后端使用私钥解密后做 MD5 比对。
 * 支持多版本密钥共存：前端获取公钥时得到版本号，登录时带回，后端按版本解密。
 * </p>
 */
public interface RsaCryptoService {

    /**
     * 获取当前生效的 RSA 公钥及其版本号
     *
     * @return 包含密钥版本号和 PEM 格式公钥的对象
     */
    RsaPublicKeyVO getPublicKey();

    /**
     * 使用指定版本的 RSA 私钥解密 Base64 编码的密文
     *
     * @param keyVersion       密钥版本号
     * @param base64Ciphertext Base64 编码的密文
     * @return 解密后的明文；找不到对应版本或解密失败返回 null
     */
    String decrypt(String keyVersion, String base64Ciphertext);
}
