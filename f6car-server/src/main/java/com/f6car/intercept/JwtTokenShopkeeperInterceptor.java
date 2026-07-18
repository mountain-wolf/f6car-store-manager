package com.f6car.intercept;


import com.f6car.constant.JwtClaimsConstant;
import com.f6car.constant.RedisKeyConstant;
import com.f6car.context.BaseContext;
import com.f6car.properties.JwtProperties;
import com.f6car.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtTokenShopkeeperInterceptor implements HandlerInterceptor {

    private final JwtProperties jwtProperties;
    private final StringRedisTemplate redisTemplate;

    /**
     * 校验jwt
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截到的不是动态方法，直接放行
            return true;
        }

        //1、从请求头中获取令牌
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        //2、校验令牌
        try {
            log.debug("jwt校验开始");
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);

            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            log.debug("当前员工id:{}", empId);

            // 按设备粒度校验 token 版本：与 Redis 中该设备的最新版本比对，
            // 不一致说明该设备已重新登录或已登出，此 token 视为失效
            Object deviceIdObj = claims.get(JwtClaimsConstant.DEVICE_ID);
            Object tokenVersionObj = claims.get(JwtClaimsConstant.TOKEN_VERSION);
            if (deviceIdObj == null || tokenVersionObj == null) {
                // 改造前签发的旧 token 不含设备信息，一律视为失效，要求重新登录
                log.debug("token 缺少设备信息，视为失效");
                response.setStatus(401);
                return false;
            }
            String versionKey = RedisKeyConstant.LOGIN_TOKEN_VERSION + empId + ":" + deviceIdObj;
            String currentVersion = redisTemplate.opsForValue().get(versionKey);
            if (currentVersion == null || !currentVersion.equals(tokenVersionObj.toString())) {
                // 版本记录不存在（已过期/被清理）或与最新版本不符，token 失效
                log.debug("token 版本不匹配，视为失效，key={}", versionKey);
                response.setStatus(401);
                return false;
            }
            BaseContext.setCurrentId(empId);

            // 解析门店 ID 并存入上下文，用于后续业务数据隔离
            Long shopId = Long.valueOf(claims.get(JwtClaimsConstant.SHOP_ID).toString());
            log.debug("当前门店id:{}", shopId);
            BaseContext.setCurrentShopId(shopId);

            //3、通过，放行
            return true;
        } catch (Exception ex) {
            //4、不通过，响应401状态码
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束后必须清理 ThreadLocal，避免线程复用时数据污染
        BaseContext.removeCurrentId();
        BaseContext.removeCurrentShopId();
    }
}
