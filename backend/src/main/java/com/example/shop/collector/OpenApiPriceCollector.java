package com.example.shop.collector;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.example.shop.common.BusinessException;
import com.example.shop.entity.PlatformProduct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 开放 API 采集器（预留实现）
 * <p>
 * 从平台配置的开放 API（base_url + 商品标识）获取价格。
 * 要求：API 为官方公开/已授权接口，遵守其调用频率限制与服务条款。
 * 平台未配置 base_url 时不可用。
 */
@Slf4j
@Component
public class OpenApiPriceCollector implements PriceCollector {

    private static final int HTTP_TIMEOUT_MS = 10_000;

    @Override
    public String sourceType() {
        return "OPEN_API";
    }

    @Override
    public PriceData collect(PlatformProduct platformProduct) {
        // 预留：演示环境未配置真实开放 API，直接抛出业务异常提示
        throw new BusinessException("OpenApiPriceCollector 未配置：请先在平台管理中设置 base_url 并实现对接逻辑");
    }

    /**
     * 预留的真实调用示例（未启用）：
     * GET {baseUrl}/price?sku={platformProductId}，响应 JSON: {"price":..,"shipping":..,"coupon":..}
     */
    @SuppressWarnings("unused")
    private PriceData doCollect(String baseUrl, String sku) {
        String body = HttpUtil.get(baseUrl + "/price?sku=" + sku, HTTP_TIMEOUT_MS);
        JSONObject json = JSONUtil.parseObj(body);
        return PriceData.of(
                json.getBigDecimal("price"),
                json.getBigDecimal("shipping"),
                json.getBigDecimal("coupon"));
    }
}
