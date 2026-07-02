package com.f6car.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类
 *
 * <p>Spring Boot 默认的 RedisTemplate 使用 JDK 序列化，存到 Redis 里的数据是乱码，
 * 既不可读也不便于排查问题。本配置将序列化方式改为：
 * <ul>
 *   <li>Key：String 序列化（可读字符串）</li>
 *   <li>Value：Jackson JSON 序列化（可读 JSON，支持 Java 8 时间类型）</li>
 * </ul>
 * </p>
 *
 * <p>配置后可以直接注入 {@code RedisTemplate<String, Object>} 或 {@code StringRedisTemplate} 使用。</p>
 */
@Configuration
public class RedisConfig {

    /**
     * 自定义 RedisTemplate，解决默认 JDK 序列化乱码问题
     *
     * <p>使用场景：存储 Java 对象（Entity、VO 等）时用此模板，值会序列化为 JSON 字符串存入 Redis。</p>
     *
     * @param factory 由 Spring Boot 根据 application.yml 中的 redis 配置自动创建的连接工厂
     * @return 配置好的 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {

        // ---- 1. 配置 Jackson 序列化器 ----
        Jackson2JsonRedisSerializer<Object> jacksonSerializer = buildJacksonSerializer();

        // ---- 2. 配置 String 序列化器（用于 Key） ----
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // ---- 3. 组装 RedisTemplate ----
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Key 使用 String 序列化（保证 Key 可读）
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Value 使用 Jackson JSON 序列化（保证 Value 可读）
        template.setValueSerializer(jacksonSerializer);
        template.setHashValueSerializer(jacksonSerializer);

        // 初始化 Template（必须调用，否则配置不生效）
        template.afterPropertiesSet();

        return template;
    }

    /**
     * 构建 Jackson2JsonRedisSerializer
     *
     * <p>
     * 关键配置说明：
     * <ul>
     *   <li>enableDefaultTyping：序列化时在 JSON 中写入类型信息，反序列化时可还原为正确的 Java 对象，
     *       而不是 LinkedHashMap。</li>
     *   <li>JavaTimeModule：支持 LocalDate、LocalDateTime 等 Java 8 时间类型的序列化。</li>
     *   <li>WRITE_DATES_AS_TIMESTAMPS：false 表示时间序列化为字符串（如 "2024-04-18T10:00:00"），
     *       而不是数字时间戳。</li>
     * </ul>
     * </p>
     */
    private Jackson2JsonRedisSerializer<Object> buildJacksonSerializer() {
        ObjectMapper objectMapper = new ObjectMapper();

        // 指定要序列化的字段的访问级别：任何访问修饰符的字段都序列化
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        // 序列化时写入类型信息，反序列化时自动恢复为对应的 Java 类型
        objectMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );

        // 注册 Java 8 时间模块，支持 LocalDate / LocalDateTime 序列化
        objectMapper.registerModule(new JavaTimeModule());

        // 时间类型序列化为 ISO 字符串，而不是时间戳数字
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(Object.class);
        serializer.setObjectMapper(objectMapper);
        return serializer;
    }
}
