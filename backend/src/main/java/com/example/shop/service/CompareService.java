package com.example.shop.service;

import com.example.shop.dto.vo.PlatformPriceVO;
import com.example.shop.dto.vo.PriceHistoryVO;

import java.util.List;

/**
 * 比价服务
 */
public interface CompareService {

    /** 商品的多平台价格列表（按到手价升序，标记最低价） */
    List<PlatformPriceVO> prices(Long productId);

    /** 商品最低价平台 */
    PlatformPriceVO lowest(Long productId);

    /** 单平台商品历史价格 */
    List<PriceHistoryVO> history(Long platformProductId, int days);

    /** 商品多平台历史趋势（图表用） */
    List<PriceHistoryVO.PlatformSeries> productHistory(Long productId, int days);

    /** 清除商品比价缓存（价格更新后调用） */
    void evictCompareCache(Long productId, Long platformProductId);
}
