package com.example.shop.common;

/**
 * 缓存 Key 与 TTL 常量
 */
public final class CacheConstants {

    private CacheConstants() {
    }

    /** 商品详情：product:detail:{productId} */
    public static final String PRODUCT_DETAIL = "product:detail:";
    /** 分类列表 */
    public static final String CATEGORY_LIST = "category:list";
    /** 平台价格列表：compare:prices:{productId} */
    public static final String COMPARE_PRICES = "compare:prices:";
    /** 最低价：compare:lowest:{productId} */
    public static final String COMPARE_LOWEST = "compare:lowest:";
    /** 历史价格：compare:history:{platformProductId}:{days} */
    public static final String COMPARE_HISTORY = "compare:history:";

    /** TTL（分钟） */
    public static final long TTL_PRODUCT_DETAIL = 10;
    public static final long TTL_CATEGORY_LIST = 30;
    public static final long TTL_COMPARE_PRICES = 5;
    public static final long TTL_COMPARE_LOWEST = 5;
    public static final long TTL_COMPARE_HISTORY = 30;
}
