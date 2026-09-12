package com.example.shop.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis 缓存读取辅助：脏缓存（反序列化失败）时自动清除并按未命中处理，避免缓存问题影响业务请求
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheHelper {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 安全读取缓存；读取失败（如序列化格式变更后的脏缓存）时删除该键并返回 null
     */
    public Object safeGet(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("缓存读取失败，清除脏缓存: {}", key, e);
            try {
                redisTemplate.delete(key);
            } catch (Exception ignore) {
                // Redis 不可用时忽略删除异常，按未命中处理
            }
            return null;
        }
    }
}
