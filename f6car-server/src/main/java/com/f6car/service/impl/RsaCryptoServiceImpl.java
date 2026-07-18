package com.f6car.service.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.f6car.service.RsaCryptoService;
import com.f6car.vo.RsaPublicKeyVO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * RSA 加解密实现（文件持久化 + 版本化密钥管理）
 * <p>
 * 密钥对持久化到 JSON 文件，服务重启后密钥不丢失，多实例部署共享同一文件。
 * 支持多版本密钥共存：最多保留一新一老两个密钥对，前端通过 keyVersion 指定使用哪把私钥解密。
 * 启动时若发现超过 2 个密钥对，自动删除最老的那个。
 * </p>
 */
@Service
@Slf4j
public class RsaCryptoServiceImpl implements RsaCryptoService {

    /** RSA 密钥长度 */
    private static final int KEY_SIZE = 2048;

    /** OAEP 填充参数：主哈希 SHA-256、MGF1 也用 SHA-256，与浏览器 Web Crypto API 保持一致 */
    private static final OAEPParameterSpec OAEP_SPEC = new OAEPParameterSpec(
            "SHA-256", "MGF1",
            new MGF1ParameterSpec("SHA-256"),
            PSource.PSpecified.DEFAULT);

    /** 密钥对持久化文件路径 */
    @Value("${f6car.rsa.key-file:keys/rsa_key_pair.json}")
    private String keyFile;

    /** 密钥轮换周期（天），默认 180 天（约 6 个月） */
    @Value("${f6car.rsa.rotate-days:0}")
    private int rotateDays;

    /** 内存中维护的密钥对列表，按创建时间从新到旧排序 */
    private volatile List<KeyEntry> keys;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 服务启动时加载或生成密钥对
     * <p>
     * 1. 若文件不存在，生成新密钥对并保存。
     * 2. 若密钥对数量超过 2 个，删除最老的，只保留一新一老。
     * 3. 若当前密钥超过轮换周期，自动生成新密钥。
     * </p>
     */
    @PostConstruct
    public void init() throws Exception {
        File file = new File(keyFile);
        if (file.exists()) {
            // 读取密钥文件（格式：{keys:[...]}）
            KeyStoreData data = objectMapper.readValue(file, KeyStoreData.class);
            List<KeyEntry> loadedKeys = data.keys == null ? new ArrayList<>() : data.keys;

            // 按创建时间从新到旧排序
            loadedKeys.sort((a, b) -> Long.compare(b.createdAt, a.createdAt));

            // 只保留 2 个（一新一老），删除最老的
            while (loadedKeys.size() > 2) {
                KeyEntry removed = loadedKeys.remove(loadedKeys.size() - 1);
                log.info("RSA 密钥对超过 2 个，删除最老版本: {}，创建时间: {}",
                        removed.keyVersion, removed.createdAt);
            }

            // 将 loadedKeys 列表封装为一个不可变（只读）列表，并赋值给 keys 变量，防止后续代码对 keys 列表进行修改
            keys = Collections.unmodifiableList(loadedKeys);
            saveKeyFile();

            if (keys.isEmpty()) {
                log.warn("密钥文件存在但无有效密钥，重新生成");
                rotate();
            } else {
                // 检查当前最新密钥是否需要轮换
                KeyEntry newest = keys.get(0);
                long ageDays = (Instant.now().toEpochMilli() - newest.createdAt) / (1000 * 60 * 60 * 24);
                if (rotateDays >= 0 && ageDays >= rotateDays) {
                    log.info("RSA 密钥已使用 {} 天，超过轮换周期 {} 天，自动轮换", ageDays, rotateDays);
                    rotate();
                } else {
                    log.info("RSA 密钥加载完成，当前共 {} 个版本，最新版本 {}，已使用 {} 天",
                            keys.size(), newest.keyVersion, ageDays);
                }
            }
        } else {
            // 首次启动，生成新密钥
            keys = Collections.emptyList();
            rotate();
            log.info("RSA 2048 密钥对已生成并保存到 {}", keyFile);
        }
    }

    /**
     * 获取当前最新版本的 RSA 公钥
     * <p>
     * 返回给前端用于加密密码，同时附带 keyVersion，登录时需回传以便后端定位对应私钥。
     * </p>
     */
    @Override
    public RsaPublicKeyVO getPublicKey() {
        // 列表已按创建时间从新到旧排序，第一个即为最新密钥
        KeyEntry newest = keys.get(0);
        // 构建返回给前端的公钥视图对象
        RsaPublicKeyVO vo = new RsaPublicKeyVO();
        // 设置密钥版本号，前端登录时需原样回传
        vo.setKeyVersion(newest.keyVersion);
        try {
            // 从 Base64 字符串还原出密钥对
            KeyPair keyPair = restoreKeyPair(newest.privateKey, newest.publicKey);
            // 将公钥转为 PEM 文本格式后放入返回对象
            vo.setPublicKeyPem(toPem(keyPair.getPublic()));
        } catch (Exception e) {
            // 还原或转换失败，抛出运行时异常终止请求
            throw new RuntimeException("获取 RSA 公钥失败", e);
        }
        // 返回包含版本号与 PEM 公钥的视图对象
        return vo;
    }

    /**
     * 解密：根据前端传入的 keyVersion 找到对应私钥解密
     */
    @Override
    public String decrypt(String keyVersion, String base64Ciphertext) {
        // 校验版本号非空，为空无法定位私钥，直接返回 null
        if (keyVersion == null || keyVersion.isEmpty()) {
            log.error("解密失败：keyVersion 为空");
            return null;
        }

        // 按 keyVersion 相等匹配，从密钥列表中找到对应的密钥条目
        KeyEntry entry = keys.stream()
                .filter(k -> keyVersion.equals(k.keyVersion))
                .findFirst()
                .orElse(null);

        // 未找到对应版本（可能已被轮换淘汰），返回 null
        if (entry == null) {
            log.error("解密失败：未找到版本为 {} 的 RSA 密钥", keyVersion);
            return null;
        }

        try {
            // 从 Base64 字符串还原出密钥对
            KeyPair keyPair = restoreKeyPair(entry.privateKey, entry.publicKey);
            // 使用还原出的私钥执行 OAEP 解密，返回明文
            return doDecrypt(keyPair.getPrivate(), base64Ciphertext);
        } catch (Exception e) {
            // 解密过程异常（如密文被篡改、参数不匹配），返回 null
            log.error("使用版本 {} 的 RSA 密钥解密失败", keyVersion, e);
            return null;
        }
    }

    /**
     * 手动触发密钥轮换
     * <p>
     * 生成新版本密钥并置于首位，若超过 2 个则删除最老版本。
     * </p>
     */
    public synchronized String rotate() {
        try {
            // 生成一对全新的 RSA 密钥
            KeyPair newKeyPair = generateKeyPair();
            // 组装新的密钥条目
            KeyEntry entry = new KeyEntry();
            // 记录创建时间戳，用于排序与轮换周期计算
            entry.createdAt = Instant.now().toEpochMilli();
            // 版本号由创建时间戳生成，作为对外的唯一标识
            entry.keyVersion = String.valueOf(entry.createdAt);
            // 将私钥编码为 Base64 字符串存储
            entry.privateKey = Base64.getEncoder().encodeToString(newKeyPair.getPrivate().getEncoded());
            // 将公钥编码为 Base64 字符串存储
            entry.publicKey = Base64.getEncoder().encodeToString(newKeyPair.getPublic().getEncoded());

            // 复制现有列表并将新密钥插入首位（保证最新在前）
            List<KeyEntry> newKeys = new ArrayList<>(keys);
            newKeys.add(0, entry);

            // 只保留一新一老两个版本，超出则移除最老的
            while (newKeys.size() > 2) {
                KeyEntry removed = newKeys.remove(newKeys.size() - 1);
                log.info("RSA 密钥轮换后超过 2 个，删除最老版本: {}", removed.keyVersion);
            }

            // 用不可变列表替换内存中的密钥集合
            keys = Collections.unmodifiableList(newKeys);
            // 持久化到 JSON 文件，重启后不丢失
            saveKeyFile();
            log.info("RSA 密钥轮换完成，新版本: {}", entry.keyVersion);
            // 返回新生成的版本号
            return entry.keyVersion;
        } catch (Exception e) {
            // 轮换失败抛出运行时异常
            log.error("RSA 密钥轮换失败", e);
            throw new RuntimeException("密钥轮换失败", e);
        }
    }

    // ===== 私有方法 =====

    /** 用指定私钥执行解密 */
    private String doDecrypt(PrivateKey privateKey, String base64Ciphertext) throws Exception {
        //  创建解密器
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        /**初始化，将 Cipher 设置为解密模式，并绑定私钥
         * 参数说明：
         * Cipher.DECRYPT_MODE：表示当前为解密模式。
         * privateKey：用于解密的私钥。
         * OAEP_SPEC：OAEP 填充的参数（如 OAEPParameterSpec），确保与加密时使用的参数一致。*/
        cipher.init(Cipher.DECRYPT_MODE, privateKey, OAEP_SPEC);
        // 将传入的 Base64 字符串解码为原始字节数组
        // RSA 加密后的内容通常以 Base64 格式传输或存储，解密前需要先还原为字节数组
        byte[] decoded = Base64.getDecoder().decode(base64Ciphertext);
        /**使用配置好的 Cipher 解密字节数组
        doFinal(...) —— 执行最终的加密/解密操作。
        decoded：经过 Base64 解码后的密文字节数组。*/
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    /** 生成新的 RSA 密钥对 */
    private KeyPair generateKeyPair() throws Exception {
        // 创建密钥生成器
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        // 设置密钥长度
        generator.initialize(KEY_SIZE);
        // 生成密钥对
        return generator.generateKeyPair();
    }

    /** 将公钥转为 PEM 格式 */
    private String toPem(PublicKey publicKey) {
        // 将公钥转为 Base64
        String base64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        return "-----BEGIN PUBLIC KEY-----\n" + base64 + "\n-----END PUBLIC KEY-----";
    }

    /** 从 Base64 恢复密钥对
     * 将 Base64 编码的私钥和公钥字符串转换为 Java 中的 KeyPair 对象（包含 PrivateKey 和 PublicKey）
     * 以便用于后续的加密、解密、签名、验证等操作*/
    private KeyPair restoreKeyPair(String privateKeyBase64, String publicKeyBase64) throws Exception {
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        /**keyFactory.generatePrivate(...) —— 使用 KeyFactory 生成一个 PrivateKey。
         * new PKCS8EncodedKeySpec(...) —— 构造一个 PKCS#8 格式（是一种标准格式，用于存储私钥）的私钥规范。
         * Base64.getDecoder().decode(privateKeyBase64) —— 将 Base64 编码的私钥字符串解码为原始的二进制字节数组。*/
        PrivateKey privateKey = keyFactory.generatePrivate(
                new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyBase64)));
        PublicKey publicKey = keyFactory.generatePublic(
                new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
        return new KeyPair(publicKey, privateKey);
    }

    /** 保存密钥对到 JSON 文件 */
    private void saveKeyFile() throws Exception {
        File file = new File(keyFile);
        // 确保父目录存在
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        KeyStoreData data = new KeyStoreData();
        data.keys = new ArrayList<>(keys);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
    }

    /** 密钥存储数据结构（JSON 序列化用） */
    @Data
    static class KeyStoreData {
        @JsonProperty("keys")
        private List<KeyEntry> keys;
    }

    /** 单个密钥对条目 */
    @Data
    static class KeyEntry {
        @JsonProperty("keyVersion")
        private String keyVersion;
        @JsonProperty("createdAt")
        private long createdAt;
        @JsonProperty("privateKey")
        private String privateKey;
        @JsonProperty("publicKey")
        private String publicKey;
    }
}

