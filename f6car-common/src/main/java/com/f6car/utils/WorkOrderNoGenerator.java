package com.f6car.utils;

import com.f6car.constant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 工单编号生成器
 *
 * <p>
 * 生成格式：WO + yyyyMMdd + 3位序号，示例：WO20240418001
 * </p>
 *
 * <p>
 * 实现原理：
 * 1. 以"门店ID + 当天日期"作为 Redis Key，例如：work_order:no:counter:1:20240418
 * 2. 每次生成编号时，对该 Key 执行 INCR（原子自增），得到该店铺当天的第 N 个工单
 * 3. 将序号格式化为3位数字（001、002...999）拼接到前缀上
 * 4. Key 设置过期时间为"当天剩余秒数 + 1天缓冲"，次日自动过期，序号从 001 重新开始
 * </p>
 *
 * <p>
 * 按店铺独立编号：不同店铺的工单序号互不影响，各自独立从 001 开始。
 * </p>
 */
@Slf4j
@Component
public class WorkOrderNoGenerator {

    /** 工单编号前缀 */
    private static final String PREFIX = "WO";

    /** 日期格式化：yyyyMMdd */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** 序号位数：3 位，不足左侧补 0 */
    private static final int SEQ_LENGTH = 3;

    /** 最大序号（3位：999）超出此值说明当天已开 999 张单 */
    private static final long MAX_SEQ = 999L;

    private final StringRedisTemplate redisTemplate;

    public WorkOrderNoGenerator(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 生成工单编号（按店铺独立编号）
     *
     * @param shopId 门店 ID
     * @return 工单编号，例如：WO20240418001
     * @throws RuntimeException 当天单量超过 999 时抛出异常
     */
    public String generate(Long shopId) {
        // 1. 获取当天日期字符串，例如：20240418
        String today = LocalDate.now().format(DATE_FORMATTER);

        // 2. 拼接 Redis Key，包含门店 ID 实现按店铺独立编号，例如：work_order:no:counter:1:20240418
        String redisKey = RedisKeyConstant.WORK_ORDER_NO_COUNTER + shopId + ":" + today;

        // 3. INCR 原子自增，返回自增后的值（第1次调用返回1，第2次返回2，以此类推）
        Long seq = redisTemplate.opsForValue().increment(redisKey);

        // 4. 首次自增时（seq == 1），设置过期时间 = 当天剩余秒数 + 1天缓冲（86400秒）
        //    这样到了第二天，Key 会自动过期，序号重新从 001 开始
        if (seq != null && seq == 1L) {
            // 计算当天还剩多少秒（距离明天 00:00:00 的秒数）
            LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.MIDNIGHT);
            long secondsUntilTomorrow = java.time.Duration.between(LocalDateTime.now(), todayEnd).getSeconds();
            // 过期时间 = 当天剩余秒数 + 1天缓冲，防止跨天边界导致 Key 提前过期
            long expireSeconds = secondsUntilTomorrow + 86400L;
            redisTemplate.expire(redisKey, expireSeconds, TimeUnit.SECONDS);
        }

        // 5. 校验序号是否超出上限
        if (seq == null || seq > MAX_SEQ) {
            log.error("工单编号生成失败：当天单量已超过上限 {}，shopId={}，date={}", MAX_SEQ, shopId, today);
            throw new RuntimeException("当天工单数量已达上限（" + MAX_SEQ + "），请联系管理员");
        }

        // 6. 将序号格式化为3位字符串，不足3位左侧补0，例如：1 -> "001"
        String seqStr = String.format("%0" + SEQ_LENGTH + "d", seq);

        // 7. 拼接最终工单编号：WO + 日期 + 序号
        String orderNo = PREFIX + today + seqStr;

        log.info("生成工单编号：{}（shopId={}，当天第{}单）", orderNo, shopId, seq);
        return orderNo;
    }
}
