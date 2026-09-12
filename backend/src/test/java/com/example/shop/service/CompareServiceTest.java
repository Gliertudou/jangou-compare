package com.example.shop.service;

import com.example.shop.common.CacheHelper;
import com.example.shop.dto.vo.PlatformPriceVO;
import com.example.shop.entity.Platform;
import com.example.shop.entity.PlatformProduct;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.mapper.PlatformProductMapper;
import com.example.shop.mapper.PriceHistoryMapper;
import com.example.shop.service.impl.CompareServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * 比价服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class CompareServiceTest {

    @Mock
    private PlatformProductMapper platformProductMapper;
    @Mock
    private PlatformMapper platformMapper;
    @Mock
    private PriceHistoryMapper priceHistoryMapper;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    @Mock
    private ValueOperations<String, Object> valueOperations;

    private CompareServiceImpl compareService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        lenient().when(valueOperations.get(anyString())).thenReturn(null); // 缓存未命中
        compareService = new CompareServiceImpl(platformProductMapper, platformMapper,
                priceHistoryMapper, redisTemplate, new CacheHelper(redisTemplate));
    }

    @Test
    @DisplayName("多平台价格按到手价升序且最低价标记正确")
    void pricesSortedWithLowestMark() {
        PlatformProduct jd = buildPP(1L, 1L, "8999", "0", "200", "8799");
        PlatformProduct pdd = buildPP(2L, 3L, "8499", "6", "50", "8455");
        PlatformProduct tm = buildPP(3L, 2L, "8899", "0", "300", "8599");
        when(platformProductMapper.selectList(any())).thenReturn(List.of(jd, pdd, tm));
        when(platformMapper.selectBatchIds(any())).thenReturn(List.of(
                buildPlatform(1L, "京东"), buildPlatform(2L, "天猫"), buildPlatform(3L, "拼多多")));

        List<PlatformPriceVO> prices = compareService.prices(10L);

        assertEquals(3, prices.size());
        // 升序：拼多多 8455 < 天猫 8599 < 京东 8799
        assertEquals("拼多多", prices.get(0).getPlatformName());
        assertTrue(prices.get(0).getLowest());
        assertEquals(0, prices.get(0).getFinalPrice().compareTo(BigDecimal.valueOf(8455)));
        assertEquals("天猫", prices.get(1).getPlatformName());
        assertTrue(!prices.get(1).getLowest());
    }

    @Test
    @DisplayName("lowest 返回到手价最低的平台")
    void lowestPrice() {
        PlatformProduct jd = buildPP(1L, 1L, "100", "0", "0", "100");
        PlatformProduct pdd = buildPP(2L, 3L, "95", "0", "0", "95");
        when(platformProductMapper.selectList(any())).thenReturn(List.of(jd, pdd));
        when(platformMapper.selectBatchIds(any())).thenReturn(List.of(
                buildPlatform(1L, "京东"), buildPlatform(3L, "拼多多")));

        PlatformPriceVO lowest = compareService.lowest(10L);
        assertEquals("拼多多", lowest.getPlatformName());
        assertTrue(lowest.getLowest());
        assertEquals(0, lowest.getFinalPrice().compareTo(BigDecimal.valueOf(95)));
    }

    @Test
    @DisplayName("到手价并列时全部标记最低价")
    void tieLowestMarked() {
        PlatformProduct a = buildPP(1L, 1L, "100", "0", "0", "100");
        PlatformProduct b = buildPP(2L, 3L, "110", "0", "10", "100");
        when(platformProductMapper.selectList(any())).thenReturn(List.of(a, b));
        when(platformMapper.selectBatchIds(any())).thenReturn(List.of(
                buildPlatform(1L, "京东"), buildPlatform(3L, "拼多多")));

        List<PlatformPriceVO> prices = compareService.prices(10L);
        assertTrue(prices.get(0).getLowest());
        assertTrue(prices.get(1).getLowest());
    }

    private PlatformProduct buildPP(Long id, Long platformId, String price, String ship,
                                    String coupon, String finalPrice) {
        PlatformProduct pp = new PlatformProduct();
        pp.setId(id);
        pp.setProductId(10L);
        pp.setPlatformId(platformId);
        pp.setCurrentPrice(BigDecimal.valueOf(Double.parseDouble(price)));
        pp.setShippingFee(BigDecimal.valueOf(Double.parseDouble(ship)));
        pp.setCouponAmount(BigDecimal.valueOf(Double.parseDouble(coupon)));
        pp.setFinalPrice(BigDecimal.valueOf(Double.parseDouble(finalPrice)));
        pp.setStatus(1);
        return pp;
    }

    private Platform buildPlatform(Long id, String name) {
        Platform platform = new Platform();
        platform.setId(id);
        platform.setName(name);
        return platform;
    }
}
