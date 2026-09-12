package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.common.CacheConstants;
import com.example.shop.common.BusinessException;
import com.example.shop.common.CacheHelper;
import com.example.shop.dto.vo.PlatformPriceVO;
import com.example.shop.dto.vo.PriceHistoryVO;
import com.example.shop.entity.Platform;
import com.example.shop.entity.PlatformProduct;
import com.example.shop.entity.PriceHistory;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.mapper.PlatformProductMapper;
import com.example.shop.mapper.PriceHistoryMapper;
import com.example.shop.service.CompareService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 比价服务实现
 */
@Service
@RequiredArgsConstructor
public class CompareServiceImpl implements CompareService {

    private final PlatformProductMapper platformProductMapper;
    private final PlatformMapper platformMapper;
    private final PriceHistoryMapper priceHistoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CacheHelper cacheHelper;

    @Override
    @SuppressWarnings("unchecked")
    public List<PlatformPriceVO> prices(Long productId) {
        String cacheKey = CacheConstants.COMPARE_PRICES + productId;
        Object cached = cacheHelper.safeGet(cacheKey);
        if (cached instanceof List<?> list) {
            return (List<PlatformPriceVO>) list;
        }
        List<PlatformPriceVO> vos = loadPrices(productId);
        redisTemplate.opsForValue().set(cacheKey, vos,
                CacheConstants.TTL_COMPARE_PRICES, TimeUnit.MINUTES);
        return vos;
    }

    @Override
    @SuppressWarnings("unchecked")
    public PlatformPriceVO lowest(Long productId) {
        String cacheKey = CacheConstants.COMPARE_LOWEST + productId;
        Object cached = cacheHelper.safeGet(cacheKey);
        if (cached instanceof PlatformPriceVO vo) {
            return vo;
        }
        List<PlatformPriceVO> prices = loadPrices(productId);
        if (prices.isEmpty()) {
            throw new BusinessException(404, "该商品暂无比价数据");
        }
        PlatformPriceVO lowest = prices.get(0);
        lowest.setLowest(true);
        redisTemplate.opsForValue().set(cacheKey, lowest,
                CacheConstants.TTL_COMPARE_LOWEST, TimeUnit.MINUTES);
        return lowest;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<PriceHistoryVO> history(Long platformProductId, int days) {
        int safeDays = Math.min(Math.max(days, 1), 365);
        String cacheKey = CacheConstants.COMPARE_HISTORY + platformProductId + ":" + safeDays;
        Object cached = cacheHelper.safeGet(cacheKey);
        if (cached instanceof List<?> list) {
            return (List<PriceHistoryVO>) list;
        }
        List<PriceHistory> histories = priceHistoryMapper.selectList(
                Wrappers.<PriceHistory>lambdaQuery()
                        .eq(PriceHistory::getPlatformProductId, platformProductId)
                        .ge(PriceHistory::getCapturedAt, LocalDateTime.now().minusDays(safeDays))
                        .orderByAsc(PriceHistory::getCapturedAt));
        // 缓存集合必须为 ArrayList：List.of/Stream.toList 的 ListN 为 final 类型，
        // Redis 序列化时不写入类型信息，缓存命中反序列化会失败
        List<PriceHistoryVO> vos = histories.stream().map(h -> {
            PriceHistoryVO vo = new PriceHistoryVO();
            vo.setCapturedAt(h.getCapturedAt());
            vo.setPrice(h.getPrice());
            vo.setShippingFee(h.getShippingFee());
            vo.setCouponAmount(h.getCouponAmount());
            vo.setFinalPrice(h.getFinalPrice());
            return vo;
        }).collect(Collectors.toCollection(ArrayList::new));
        redisTemplate.opsForValue().set(cacheKey, vos,
                CacheConstants.TTL_COMPARE_HISTORY, TimeUnit.MINUTES);
        return vos;
    }

    @Override
    public List<PriceHistoryVO.PlatformSeries> productHistory(Long productId, int days) {
        List<PlatformPriceVO> prices = prices(productId);
        return prices.stream().map(price -> {
            PriceHistoryVO.PlatformSeries series = new PriceHistoryVO.PlatformSeries();
            series.setPlatformId(price.getPlatformId());
            series.setPlatformName(price.getPlatformName());
            series.setPlatformProductId(price.getPlatformProductId());
            series.setPoints(history(price.getPlatformProductId(), days).stream().map(h -> {
                PriceHistoryVO.Point point = new PriceHistoryVO.Point();
                point.setCapturedAt(h.getCapturedAt());
                point.setFinalPrice(h.getFinalPrice());
                return point;
            }).toList());
            return series;
        }).toList();
    }

    @Override
    public void evictCompareCache(Long productId, Long platformProductId) {
        if (productId != null) {
            redisTemplate.delete(CacheConstants.COMPARE_PRICES + productId);
            redisTemplate.delete(CacheConstants.COMPARE_LOWEST + productId);
        }
        if (platformProductId != null) {
            // 删除该平台商品所有天数的历史价格缓存
            Set<String> keys = redisTemplate.keys(CacheConstants.COMPARE_HISTORY + platformProductId + ":*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        }
    }

    /** 查询并组装多平台价格（升序 + 最低价标记） */
    private List<PlatformPriceVO> loadPrices(Long productId) {
        List<PlatformProduct> pps = platformProductMapper.selectList(
                Wrappers.<PlatformProduct>lambdaQuery()
                        .eq(PlatformProduct::getProductId, productId)
                        .eq(PlatformProduct::getStatus, 1));
        if (pps.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, Platform> platformMap = platformMapper.selectBatchIds(
                        pps.stream().map(PlatformProduct::getPlatformId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Platform::getId, Function.identity()));

        List<PlatformPriceVO> vos = pps.stream().map(pp -> {
            Platform platform = platformMap.get(pp.getPlatformId());
            PlatformPriceVO vo = new PlatformPriceVO();
            vo.setPlatformId(pp.getPlatformId());
            vo.setPlatformName(platform != null ? platform.getName() : "未知平台");
            vo.setPlatformCode(platform != null ? platform.getCode() : null);
            vo.setPlatformLogo(platform != null ? platform.getLogo() : null);
            vo.setPlatformProductId(pp.getId());
            vo.setPlatformProductName(pp.getPlatformProductName());
            vo.setUrl(pp.getPlatformProductUrl());
            vo.setCurrentPrice(pp.getCurrentPrice());
            vo.setShippingFee(pp.getShippingFee());
            vo.setCouponAmount(pp.getCouponAmount());
            vo.setFinalPrice(pp.getFinalPrice());
            vo.setUpdateTime(pp.getUpdateTime());
            vo.setLowest(false);
            return vo;
        }).sorted(Comparator.comparing(PlatformPriceVO::getFinalPrice))
                .collect(Collectors.toCollection(ArrayList::new));

        // 标记最低价（到手价并列时全部标记）
        if (!vos.isEmpty()) {
            BigDecimal min = vos.get(0).getFinalPrice();
            vos.forEach(vo -> {
                if (vo.getFinalPrice().compareTo(min) == 0) {
                    vo.setLowest(true);
                }
            });
        }
        return vos;
    }
}
