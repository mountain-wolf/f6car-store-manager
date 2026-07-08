package com.f6car.service.impl;

import com.f6car.service.RsaCryptoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

/**
 * RSA 加解密实现
 * 服务启动时自动生成 2048 位 RSA 密钥对，私钥保存在内存中不落地，
 * 公钥通过接口暴露给前端用于密码加密。
 */
@Service
@Slf4j
public class RsaCryptoServiceImpl implements RsaCryptoService {

    private final KeyPair keyPair;

    public RsaCryptoServiceImpl() throws Exception {
        // 创建一个 RSA 算法的密钥对生成器
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        // 设置密钥长度为 2048 位
        generator.initialize(2048);
        // 随机生成密钥对
        this.keyPair = generator.generateKeyPair();
        log.info("RSA 2048 密钥对已生成");
    }

    @Override
    public String getPublicKeyPem() {
        // 获取公钥的二进制编码
        byte[] encoded = keyPair.getPublic().getEncoded();
        // 将二进制数据转换为 Base64 字符串，便于在网络中传输
        String base64 = Base64.getEncoder().encodeToString(encoded);
        // 封装为 PEM 格式（PEM 是标准的公钥格式）
        return "-----BEGIN PUBLIC KEY-----\n" + base64 + "\n-----END PUBLIC KEY-----";
    }

    @Override
    public String decrypt(String base64Ciphertext) {
        try {
            /*
            * 创建 Cipher 对
            * RSA                                - 算法
            * ECB                                - 工作模式（电子密码本）
            * OAEPWithSHA-256AndMGF1Padding      - 填充方案
            */
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
            // 显式指定 OAEP 参数：主哈希 SHA-256、MGF1 也使用 SHA-256，与浏览器 Web Crypto API 保持一致
            OAEPParameterSpec spec = new OAEPParameterSpec(
                    "SHA-256", "MGF1",
                    new MGF1ParameterSpec("SHA-256"),
                    PSource.PSpecified.DEFAULT);
            /*
            * 初始化 Cipher 对象为解密状态
            * Cipher.DECRYPT_MODE - 设置为解密模式
            * keyPair.getPrivate() - 使用私钥
            * spec - 填充参数
            */
            cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate(), spec);
            // 将前端发送的 Base64 编码的密文转换为二进制数据
            byte[] decoded = Base64.getDecoder().decode(base64Ciphertext);
            // 执行解密
            byte[] decrypted = cipher.doFinal(decoded);
            // 将二进制数据转换为字符串并返回
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("RSA 解密失败", e);
            return null;
        }
    }
}
