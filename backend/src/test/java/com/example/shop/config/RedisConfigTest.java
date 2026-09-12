package com.example.shop.config;

import com.example.shop.dto.vo.PlatformPriceVO;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Redis 序列化回归测试：验证缓存值（ArrayList / POJO / 空 List）可完整往返，
 * 防止类型信息配置回退导致缓存命中时 500
 */
class RedisConfigTest {

    private final GenericJackson2JsonRedisSerializer serializer =
            new GenericJackson2JsonRedisSerializer(RedisConfig.redisObjectMapper());

    private PlatformPriceVO sample() {
        PlatformPriceVO vo = new PlatformPriceVO();
        vo.setPlatformId(1L);
        vo.setPlatformName("京东");
        vo.setCurrentPrice(new BigDecimal("5999.00"));
        vo.setShippingFee(new BigDecimal("6.00"));
        vo.setCouponAmount(new BigDecimal("50.00"));
        vo.setFinalPrice(new BigDecimal("5955.00"));
        vo.setUpdateTime(LocalDateTime.of(2026, 9, 12, 10, 0, 0));
        vo.setLowest(true);
        return vo;
    }

    @Test
    void arrayListRoundTrip() {
        List<PlatformPriceVO> source = new ArrayList<>(List.of(sample(), sample()));
        byte[] bytes = serializer.serialize(source);

        Object result = serializer.deserialize(bytes);

        List<?> list = assertInstanceOf(List.class, result);
        assertEquals(2, list.size());
        PlatformPriceVO vo = assertInstanceOf(PlatformPriceVO.class, list.get(0));
        assertEquals(new BigDecimal("5955.00"), vo.getFinalPrice());
        assertEquals(LocalDateTime.of(2026, 9, 12, 10, 0, 0), vo.getUpdateTime());
        assertTrue(vo.getLowest());
    }

    @Test
    void emptyArrayListRoundTrip() {
        byte[] bytes = serializer.serialize(new ArrayList<PlatformPriceVO>());

        Object result = serializer.deserialize(bytes);

        List<?> list = assertInstanceOf(List.class, result);
        assertTrue(list.isEmpty());
    }

    @Test
    void pojoRoundTrip() {
        byte[] bytes = serializer.serialize(sample());

        Object result = serializer.deserialize(bytes);

        PlatformPriceVO vo = assertInstanceOf(PlatformPriceVO.class, result);
        assertEquals("京东", vo.getPlatformName());
        assertEquals(new BigDecimal("5999.00"), vo.getCurrentPrice());
        assertEquals(LocalDateTime.of(2026, 9, 12, 10, 0, 0), vo.getUpdateTime());
    }
}
