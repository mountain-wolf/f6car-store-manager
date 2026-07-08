package com.f6car.controller.admin;

import com.f6car.constant.JwtClaimsConstant;
import com.f6car.constant.MessageConstant;
import com.f6car.constant.RedisKeyConstant;
import com.f6car.dto.RefreshTokenDTO;
import com.f6car.dto.ShopkeeperLoginDTO;
import com.f6car.entity.Shopkeeper;
import com.f6car.properties.JwtProperties;
import com.f6car.result.Result;
import com.f6car.service.RsaCryptoService;
import com.f6car.service.ShopkeeperService;
import com.f6car.utils.JwtUtil;
import com.f6car.vo.ShopkeeperLoginVO;
import com.f6car.vo.TokenRefreshVO;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 店长认证相关接口
 * <p>
 * 认证流程采用双 Token 机制：
 * 1. 登录成功后服务端生成 access token（短期）和 refresh token（长期）。
 * 2. 前端请求接口时携带 access token；access token 过期后服务端返回 401。
 * 3. 前端用 refresh token 调用 /user/refresh 换取新的双 token，实现无感续期。
 * 4. 退出登录时调用 /user/logout 吊销当前 refresh token，使其无法继续续期。
 * </p>
 */
@RestController
@RequestMapping("/user")
@Slf4j
@Tag(name = "店长相关接口")
@RequiredArgsConstructor
public class ShopkeeperController {

    /** 店长服务：用于校验账号密码 */
    private final ShopkeeperService shopkeeperService;
    /** JWT 配置：读取密钥、access token 有效期、refresh token 有效期等 */
    private final JwtProperties jwtProperties;
    /** RSA 加解密服务：用于登录时加密密码 */
    private final RsaCryptoService rsaCryptoService;
    /** Redisson 客户端：用于缓存 refresh token，实现 token 吊销与多端区分 */
    private final RedissonClient redissonClient;

    /**
     * 店长登录
     * <p>
     * 校验账号密码成功后，生成 access token 和 refresh token 返回给前端，
     * 同时将 refresh token 的 jti 存入 Redis，用于后续刷新和吊销。
     * </p>
     */
    @PostMapping("/login")
    @Operation(summary = "店长登录")
    public Result<ShopkeeperLoginVO> login(@Valid @RequestBody ShopkeeperLoginDTO shopkeeperLoginDTO) {
        // 记录登录日志，日志中只输出手机号，禁止输出密码等敏感信息
        log.info("店长登录：phone={}", shopkeeperLoginDTO.getPhone());

        // 1. 调用 service 校验账号密码，失败会抛出业务异常
        Shopkeeper shopkeeper = shopkeeperService.login(shopkeeperLoginDTO);

        // 2. 校验通过后，生成 access token 和 refresh token
        //    createTokenPair 内部会把 refresh token 的 jti 存入 Redis
        TokenPair tokenPair = createTokenPair(shopkeeper.getId());

        // 3. 使用 Builder 组装登录返回对象
        ShopkeeperLoginVO shopkeeperLoginVO = ShopkeeperLoginVO.builder()
                // 用户 ID
                .id(shopkeeper.getId())
                // 用户名
                .userName(shopkeeper.getUsername())
                // 姓名
                .name(shopkeeper.getName())
                // 手机号
                .phone(shopkeeper.getPhone())
                // 短期访问令牌，前端请求接口时携带
                .accessToken(tokenPair.accessToken)
                // 长期刷新令牌，access token 过期后用于续期
                .refreshToken(tokenPair.refreshToken)
                // access token 有效期，由毫秒转换为秒返回给前端
                .expiresIn(jwtProperties.getAdminTtl() / 1000)
                .build();

        // 4. 返回登录成功结果
        return Result.success(shopkeeperLoginVO);
    }

    /**
     * 刷新 access token
     * <p>
     * 使用 refresh token 换取新的 access token 和新的 refresh token（refresh token 轮换）。
     * 校验 refresh token 合法性，并检查 Redis 中是否存在对应 jti；
     * 若不存在说明已过期或被吊销，返回未登录错误。
     * </p>
     */
    @PostMapping("/refresh")
    @Operation(summary = "刷新 access token")
    public Result<TokenRefreshVO> refresh(@Valid @RequestBody RefreshTokenDTO refreshTokenDTO) {
        // 1. 调用 refreshTokenPair 校验 refresh token 并生成新的双 token
        TokenPair tokenPair = refreshTokenPair(refreshTokenDTO.getRefreshToken());

        // 2. 如果 tokenPair 为 null，说明 refresh token 无效、过期或被吊销
        if (tokenPair == null) {
            // 返回未登录错误，前端收到后应跳转登录页
            return Result.error(MessageConstant.USER_NOT_LOGIN);
        }

        // 3. 刷新成功，组装新的 token 信息返回
        return Result.success(TokenRefreshVO.builder()
                // 新的短期访问令牌
                .accessToken(tokenPair.accessToken)
                // 新的长期刷新令牌（已轮换）
                .refreshToken(tokenPair.refreshToken)
                // 新的 access token 有效期（秒）
                .expiresIn(jwtProperties.getAdminTtl() / 1000)
                .build());
    }

    /**
     * 员工退出
     * <p>
     * 吊销当前 refresh token，使其无法再换取 access token。
     * access token 短期有效，无需额外维护黑名单，过期后自然失效。
     * </p>
     */
    @PostMapping("/logout")
    @Operation(summary = "员工退出")
    public Result<Void> logout(@Valid @RequestBody RefreshTokenDTO refreshTokenDTO) {
        // 1. 调用 revokeRefreshToken 删除 Redis 中对应的 refresh token 记录
        revokeRefreshToken(refreshTokenDTO.getRefreshToken());

        // 2. 返回退出成功结果
        return Result.success();
    }

    /**
     * 获取 RSA 公钥
     * <p>
     * 登录前前端调用此接口获取公钥，用于对密码进行 RSA 加密。
     * </p>
     */
    @GetMapping("/public-key")
    @Operation(summary = "获取 RSA 公钥")
    public Result<String> publicKey() {
        // 从 RsaCryptoService 获取 PEM 格式公钥并返回
        return Result.success(rsaCryptoService.getPublicKeyPem());
    }

    /**
     * 生成 access token + refresh token 并缓存 refresh token
     * <p>
     * 1. 生成唯一的 jti（JWT ID），用于标识本次 refresh token。
     * 2. access token 只携带用户 ID 和 token 类型，有效期短。
     * 3. refresh token 携带用户 ID、token 类型和 jti，有效期长。
     * 4. 将 jti 存入 Redis，key 格式为 f6car:refresh_token:{userId}:{jti}，实现可吊销与多端区分。
     * </p>
     *
     * @param userId 用户 ID
     * @return 双 token 对
     */
    private TokenPair createTokenPair(Long userId) {
        // 生成唯一的 refresh token 标识（UUID 去掉横线，用于 Redis key 和 JWT jti）
        String jti = UUID.randomUUID().toString().replace("-", "");

        // 创建 access token 的声明集合
        Map<String, Object> accessClaims = new HashMap<>();
        // 放入用户 ID，后续拦截器通过该字段识别当前登录用户
        accessClaims.put(JwtClaimsConstant.EMP_ID, userId);
        // 放入 token 类型，标识这是 access token
        accessClaims.put(JwtClaimsConstant.TOKEN_TYPE, JwtClaimsConstant.TOKEN_TYPE_ACCESS);
        // 调用 JwtUtil 生成 access token
        // 第一个参数是签名密钥，第二个参数是有效期（毫秒），第三个参数是声明集合
        String accessToken = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                accessClaims);

        // 创建 refresh token 的声明集合
        Map<String, Object> refreshClaims = new HashMap<>();
        // 放入用户 ID，刷新时用于知道为哪个用户生成新 token
        refreshClaims.put(JwtClaimsConstant.EMP_ID, userId);
        // 放入 token 类型，标识这是 refresh token
        refreshClaims.put(JwtClaimsConstant.TOKEN_TYPE, JwtClaimsConstant.TOKEN_TYPE_REFRESH);
        // 放入 jti，用于在 Redis 中唯一标识该 refresh token
        refreshClaims.put(JwtClaimsConstant.REFRESH_JTI, jti);
        // 调用 JwtUtil 生成 refresh token，有效期使用 adminRefreshTtl（较长）
        String refreshToken = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminRefreshTtl(),
                refreshClaims);

        // 拼接 Redis key：f6car:refresh_token:{userId}:{jti}
        String refreshKey = RedisKeyConstant.REFRESH_TOKEN + userId + ":" + jti;
        // 获取 Redisson 的桶对象，用于操作该 key
        RBucket<String> bucket = redissonClient.getBucket(refreshKey);
        // 存入一个占位值 "1"，并设置过期时间与 refresh token 一致
        bucket.set("1", jwtProperties.getAdminRefreshTtl(), TimeUnit.MILLISECONDS);

        // 返回封装好的双 token
        return new TokenPair(accessToken, refreshToken);
    }

    /**
     * 使用 refresh token 换新的 token 对（refresh token 轮换）
     * <p>
     * 1. 解析 refresh token，校验 token 类型必须为 refresh。
     * 2. 从声明中获取用户 ID 和 jti。
     * 3. 检查 Redis 中是否存在该 jti；不存在说明已过期或被吊销。
     * 4. 删除旧的 refresh token，生成新的双 token 返回（轮换机制）。
     * </p>
     *
     * @param refreshToken 刷新令牌
     * @return 新的 token 对；无效或过期返回 null
     */
    private TokenPair refreshTokenPair(String refreshToken) {
        try {
            // 使用 JWT 密钥解析 refresh token
            // 如果签名错误、过期或格式不对会抛异常，进入 catch 返回 null
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), refreshToken);

            // 从声明中取出 token 类型
            Object tokenType = claims.get(JwtClaimsConstant.TOKEN_TYPE);
            // 校验 token 类型必须是 refresh，防止用 access token 来刷新
            if (!JwtClaimsConstant.TOKEN_TYPE_REFRESH.equals(tokenType)) {
                // 类型不匹配，返回 null 表示刷新失败
                return null;
            }

            // 从声明中取出用户 ID，并转换为 Long 类型
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            // 从声明中取出 jti，这是 refresh token 的唯一标识
            String jti = claims.get(JwtClaimsConstant.REFRESH_JTI).toString();

            // 根据 userId 和 jti 拼接 Redis 中的 key
            String refreshKey = RedisKeyConstant.REFRESH_TOKEN + userId + ":" + jti;
            // 获取 Redis 中该 refresh token 的桶对象
            RBucket<String> bucket = redissonClient.getBucket(refreshKey);

            // 检查该 key 是否还存在
            // 不存在说明 refresh token 已过期，或已被吊销/轮换
            if (!bucket.isExists()) {
                // Redis 中没有记录，返回 null
                return null;
            }

            // 存在则立即删除旧的 refresh token，确保一个 refresh token 只能使用一次
            bucket.delete();
            // 生成新的 access token 和新的 refresh token 返回（refresh token 轮换）
            return createTokenPair(userId);
        } catch (Exception e) {
            // 解析失败或出现其它异常，记录警告日志，返回 null 表示刷新失败
            log.warn("refresh token 校验失败", e);
            return null;
        }
    }

    /**
     * 吊销 refresh token
     * <p>
     * 退出登录时调用：解析 refresh token 获取 jti，然后从 Redis 中删除对应 key，
     * 使该 refresh token 无法再换取 access token。
     * </p>
     */
    private void revokeRefreshToken(String refreshToken) {
        try {
            // 解析 refresh token，获取其中的声明
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), refreshToken);
            // 取出 token 类型
            Object tokenType = claims.get(JwtClaimsConstant.TOKEN_TYPE);

            // 只处理 refresh token，如果不是则直接返回
            if (!JwtClaimsConstant.TOKEN_TYPE_REFRESH.equals(tokenType)) {
                return;
            }

            // 取出用户 ID
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            // 取出 jti
            String jti = claims.get(JwtClaimsConstant.REFRESH_JTI).toString();

            // 拼接 Redis key
            String refreshKey = RedisKeyConstant.REFRESH_TOKEN + userId + ":" + jti;
            // 删除 Redis 中的该 key，完成吊销
            // 吊销后该 refresh token 无法再换取 access token
            redissonClient.getBucket(refreshKey).delete();
        } catch (Exception e) {
            // 解析失败也记录日志，不影响退出结果
            log.warn("吊销 refresh token 失败", e);
        }
    }

    /**
     * token 对内部类
     * <p>用于方法间传递一次生成的 access token 和 refresh token。</p>
     */
    private static class TokenPair {
        /** 访问令牌，短期有效，用于接口鉴权 */
        final String accessToken;
        /** 刷新令牌，长期有效，用于 access token 过期后续期 */
        final String refreshToken;

        TokenPair(String accessToken, String refreshToken) {
            // 通过构造方法初始化两个 final 字段
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
    }
}
