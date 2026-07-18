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
     * 在分布式锁保护下执行业务逻辑。
     * <p>
     * 不设锁自动释放时间，改由 Redisson 看门狗（watchdog）自动续期：
     * 持锁线程存活期间锁不会过期，业务执行完由方法内部显式释放；
     * 若持锁进程崩溃/退出，看门狗停止续期，锁到期后自动释放，避免死锁。
     * </p>
     *
     * @param lockKey     锁 key，包含操作标识 + 资源标识
     * @param waitSeconds 获取锁最大等待秒数
     * @param supplier    业务逻辑
     * @param <T>         返回值类型
     * @return 业务逻辑返回值
     */
    <T> T executeWithLock(String lockKey, long waitSeconds, Supplier<T> supplier);

    /**
     * 在分布式锁保护下执行业务逻辑（无返回值）
     */
    default void executeWithLock(String lockKey, long waitSeconds, Runnable runnable) {
        executeWithLock(lockKey, waitSeconds, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 在读锁（共享锁）保护下执行业务逻辑。
     * <p>
     * 同一 lockKey 上的多个读锁可同时持有、互不阻塞，但与写锁互斥。
     * 适用于允许彼此并发、仅靠数据库原子条件兑底的写操作（如扣款、扣次、充值）。
     * </p>
     */
    <T> T executeWithReadLock(String lockKey, long waitSeconds, Supplier<T> supplier);

    /**
     * 在读锁（共享锁）保护下执行业务逻辑（无返回值）
     */
    default void executeWithReadLock(String lockKey, long waitSeconds, Runnable runnable) {
        executeWithReadLock(lockKey, waitSeconds, () -> {
            runnable.run();
            return null;
        });
    }

    /**
     * 在写锁（排他锁）保护下执行业务逻辑。
     * <p>
     * 同一 lockKey 上的写锁独占：与所有读锁、其他写锁均互斥。
     * 适用于需要独占整个资源的操作（如修改、删除整张卡）。
     * </p>
     */
    <T> T executeWithWriteLock(String lockKey, long waitSeconds, Supplier<T> supplier);

    /**
     * 在写锁（排他锁）保护下执行业务逻辑（无返回值）
     */
    default void executeWithWriteLock(String lockKey, long waitSeconds, Runnable runnable) {
        executeWithWriteLock(lockKey, waitSeconds, () -> {
            runnable.run();
            return null;
        });
    }
}
