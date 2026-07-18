package com.f6car.service.impl;

import com.f6car.constant.MessageConstant;
import com.f6car.exception.OrderBusinessException;
import com.f6car.service.DistributedLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 基于 Redisson 的分布式锁实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DistributedLockServiceImpl implements DistributedLockService {

    private final RedissonClient redissonClient;

    @Override
    public <T> T executeWithLock(String lockKey, long waitSeconds, Supplier<T> supplier) {
        return doExecute(redissonClient.getLock(lockKey), "互斥锁", lockKey, waitSeconds, supplier);
    }

    @Override
    public <T> T executeWithReadLock(String lockKey, long waitSeconds, Supplier<T> supplier) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(lockKey);
        return doExecute(rwLock.readLock(), "读锁", lockKey, waitSeconds, supplier);
    }

    @Override
    public <T> T executeWithWriteLock(String lockKey, long waitSeconds, Supplier<T> supplier) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(lockKey);
        return doExecute(rwLock.writeLock(), "写锁", lockKey, waitSeconds, supplier);
    }

    /**
     * 获锁-执行-释锁的通用模板，互斥锁/读锁/写锁共用。
     * <p>
     * 不指定 leaseTime，启用 Redisson 看门狗自动续期：持锁线程存活期间锁不会过期，
     * 业务执行完由 finally 显式 unlock 释放；持锁进程崩溃/退出后看门狗停止续期，
     * 锁到期自动释放，避免死锁。
     * </p>
     */
    private <T> T doExecute(RLock lock, String lockType, String lockKey, long waitSeconds, Supplier<T> supplier) {
        boolean locked = false;
        try {
            locked = lock.tryLock(waitSeconds, TimeUnit.SECONDS);
            if (!locked) {
                log.warn("获取分布式{}失败：{}", lockType, lockKey);
                throw new OrderBusinessException(MessageConstant.OPERATION_TOO_FREQUENT);
            }
            log.debug("获取分布式{}成功：{}", lockType, lockKey);
            return supplier.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式{}被中断：{}", lockType, lockKey, e);
            throw new OrderBusinessException(MessageConstant.UNKNOWN_ERROR);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("释放分布式{}：{}", lockType, lockKey);
            }
        }
    }
}
