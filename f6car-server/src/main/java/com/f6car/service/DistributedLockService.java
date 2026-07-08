package com.f6car.service;

import java.util.function.Supplier;

/**
 * 分布式锁服务
 * <p>
 * 基于 Redis + Redisson，用于防止同一账号对同一关键操作并发执行，
 * 例如多端同时提交工单、同时修改同一工单收款状态等。
 * </p>
 */
public interface DistributedLockService {

    /**
     * 在分布式锁保护下执行业务逻辑
     *
     * @param lockKey     锁 key，建议包含用户 ID + 操作标识 + 资源标识
     * @param waitSeconds 获取锁最大等待秒数
     * @param leaseSeconds 锁自动释放秒数（业务执行时间应小于该值）
     * @param supplier    业务逻辑
     * @param <T>         返回值类型
     * @return 业务逻辑返回值
     */
    <T> T executeWithLock(String lockKey, long waitSeconds, long leaseSeconds, Supplier<T> supplier);

    /**
     * 在分布式锁保护下执行业务逻辑（无返回值）
     */
    default void executeWithLock(String lockKey, long waitSeconds, long leaseSeconds, Runnable runnable) {
        executeWithLock(lockKey, waitSeconds, leaseSeconds, () -> {
            runnable.run();
            return null;
        });
    }
}
