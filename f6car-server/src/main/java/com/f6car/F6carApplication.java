package com.f6car;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement  // 开启注解方式的事务管理
@Slf4j
@EnableCaching                // 开启缓存注解功能
@EnableScheduling             // 开启任务调度
public class F6carApplication {
    public static void main(String[] args) {
        SpringApplication.run(F6carApplication.class, args);
        log.info("F6智慧门店管理系统启动成功！");
    }
}
