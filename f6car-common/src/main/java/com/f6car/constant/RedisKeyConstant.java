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
     * 用户 refresh token 前缀
     * <p>
     * 完整 Key 示例：f6car:refresh_token:1:a1b2c3d4
     * 使用方式：RedisKeyConstant.REFRESH_TOKEN + userId + ":" + jti
     * </p>
     */
    public static final String REFRESH_TOKEN = "f6car:refresh_token:";

}
