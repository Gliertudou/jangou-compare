package com.example.shop.collector;

import com.example.shop.entity.PlatformProduct;

/**
 * 价格采集器统一接口
 * <p>
 * 所有采集行为必须遵守 robots.txt、平台条款和当地法律。
 * 禁止实现登录绕过、验证码识别、代理池等任何反反爬手段。
 */
public interface PriceCollector {

    /**
     * 来源类型标识，对应 platform.source_type：
     * MOCK / OPEN_API / PUBLIC_PAGE
     */
    String sourceType();

    /**
     * 采集指定平台商品的最新价格
     *
     * @param platformProduct 平台商品（含当前价格，可用于模拟波动基准）
     * @return 采集到的价格数据
     * @throws Exception 采集失败（由任务重试机制处理）
     */
    PriceData collect(PlatformProduct platformProduct) throws Exception;
}
