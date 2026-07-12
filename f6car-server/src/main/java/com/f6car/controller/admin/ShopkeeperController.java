package com.f6car.controller.admin;

import com.f6car.constant.JwtClaimsConstant;
import com.f6car.constant.MessageConstant;
import com.f6car.dto.ShopkeeperLoginDTO;
import com.f6car.entity.Shopkeeper;
import com.f6car.properties.JwtProperties;
import com.f6car.result.Result;
import com.f6car.service.RsaCryptoService;
import com.f6car.service.ShopkeeperService;
import com.f6car.utils.JwtUtil;
import com.f6car.vo.RsaPublicKeyVO;
import com.f6car.vo.ShopkeeperLoginVO;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 店长认证相关接口
 * <p>
 * 认证流程采用单 Token 机制：
 * 1. 登录成功后服务端生成一个 token，有效期 1 天。
 * 2. 前端请求接口时携带该 token；token 过期后服务端返回 401。
 * 3. token 过期后前端直接跳转登录页重新登录，不再使用 refresh token 续期。
 * 4. 退出登录为纯客户端行为，服务端只需返回成功即可（JWT 无状态）。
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
    /** JWT 配置：读取密钥、token 有效期等 */
    private final JwtProperties jwtProperties;
    /** RSA 加解密服务：用于登录时加密密码 */
    private final RsaCryptoService rsaCryptoService;

    /**
     * 店长登录
     * <p>
     * 校验账号密码成功后，生成单 token 返回给前端，token 有效期 1 天。
     * </p>
     */
    @PostMapping("/login")
    @Operation(summary = "店长登录")
    public Result<ShopkeeperLoginVO> login(@Valid @RequestBody ShopkeeperLoginDTO shopkeeperLoginDTO) {
        // 记录登录日志，日志中只输出手机号，禁止输出密码等敏感信息
        log.info("店长登录：phone={}", shopkeeperLoginDTO.getPhone());

        // 1. RSA 解密密码：根据前端传入的 keyVersion 找到对应私钥
        String decryptedPassword = rsaCryptoService.decrypt(
                shopkeeperLoginDTO.getKeyVersion(), shopkeeperLoginDTO.getPassword());
        if (decryptedPassword == null) {
            log.warn("RSA 解密失败，keyVersion={}", shopkeeperLoginDTO.getKeyVersion());
            return Result.error(MessageConstant.PASSWORD_ERROR);
        }
        // 将解密后的明文密码回填到 DTO 中供 service 做 MD5 比对
        shopkeeperLoginDTO.setPassword(decryptedPassword);

        // 2. 调用 service 校验账号密码，失败会抛出业务异常
        Shopkeeper shopkeeper = shopkeeperService.login(shopkeeperLoginDTO);

        // 3. 校验通过后，生成单 token（携带 shopId 用于数据隔离）
        String token = createToken(shopkeeper.getId(), shopkeeper.getShopId());

        // 4. 使用 Builder 组装登录返回对象
        ShopkeeperLoginVO shopkeeperLoginVO = ShopkeeperLoginVO.builder()
                // 用户 ID
                .id(shopkeeper.getId())
                // 用户名
                .userName(shopkeeper.getUsername())
                // 姓名
                .name(shopkeeper.getName())
                // 手机号
                .phone(shopkeeper.getPhone())
                // 访问令牌，前端请求接口时携带
                .token(token)
                // token 有效期，由毫秒转换为秒返回给前端
                .expiresIn(jwtProperties.getAdminTtl() / 1000)
                .build();

        // 5. 返回登录成功结果
        return Result.success(shopkeeperLoginVO);
    }

    /**
     * 员工退出
     * <p>
     * 单 token 模式下，服务端无需维护 token 黑名单，直接返回成功。
     * 前端收到响应后清除本地 token 并跳转登录页即可。
     * </p>
     */
    @PostMapping("/logout")
    @Operation(summary = "员工退出")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 获取 RSA 公钥
     * <p>
     * 登录前前端调用此接口获取公钥及其版本号，用于对密码进行 RSA 加密。
     * 登录时需将 keyVersion 传回后端，后端据此选择对应私钥解密。
     * </p>
     */
    @GetMapping("/public-key")
    @Operation(summary = "获取 RSA 公钥")
    public Result<RsaPublicKeyVO> publicKey() {
        return Result.success(rsaCryptoService.getPublicKey());
    }

    /**
     * 生成单 token
     * <p>
     * token 携带用户 ID 和所属门店 ID，有效期 1 天。
     * 门店 ID 用于后续业务数据隔离，拦截器解析后存入 BaseContext。
     * </p>
     *
     * @param userId 用户 ID
     * @param shopId 所属门店 ID
     * @return token 字符串
     */
    private String createToken(Long userId, Long shopId) {
        Map<String, Object> claims = new HashMap<>();
        // 放入用户 ID，后续拦截器通过该字段识别当前登录用户
        claims.put(JwtClaimsConstant.EMP_ID, userId);
        // 放入门店 ID，拦截器解析后存入 BaseContext，用于业务数据隔离
        claims.put(JwtClaimsConstant.SHOP_ID, shopId);
        // 调用 JwtUtil 生成 token，第一个参数是签名密钥，第二个参数是有效期（毫秒），第三个参数是声明集合
        return JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
    }
}

