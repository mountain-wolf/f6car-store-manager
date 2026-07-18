package com.f6car.constant;

/**
 * Redis Key 常量类
 * <p>
 * 规范：所有 Redis Key 统一在此定义，避免散落在业务代码里难以维护。
 * Key 格式：业务模块:功能:具体标识
 * </p>
 */
public class RedisKeyConstant {

    /**
     * 工单编号每日自增计数器
     * <p>
     * 完整 Key 示例：work_order:no:counter:20240418
     * 使用方式：RedisKeyConstant.WORK_ORDER_NO_COUNTER + 日期字符串
     * </p>
     */
    public static final String WORK_ORDER_NO_COUNTER = "work_order:no:counter:";

    /**
     * 分布式锁前缀
     * <p>
     * 完整 Key 示例：f6car:lock:user:1:op:work-order:submit
     * 使用方式：RedisKeyConstant.LOCK_PREFIX + 业务锁标识
     * </p>
     */
    public static final String LOCK_PREFIX = "f6car:lock:";

    /**
     * 登录 token 版本号（按设备粒度）
     * <p>
     * 完整 Key 示例：login:token:version:{empId}:{deviceId}
     * 使用方式：RedisKeyConstant.LOGIN_TOKEN_VERSION + empId + ":" + deviceId
     * 同一设备每次登录对该 Key 执行 INCR，JWT 携带的旧版本号将与最新值不符而失效；
     * 不同设备各自维护独立版本号，互不影响，从而支持多设备同时在线。
     * </p>
     */
    public static final String LOGIN_TOKEN_VERSION = "login:token:version:";

}
