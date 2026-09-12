package com.example.shop.collector;

import com.example.shop.common.BusinessException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 采集器注册表：按来源类型（platform.source_type）查找对应采集器
 */
@Component
public class CollectorRegistry {

    private final Map<String, PriceCollector> collectors;

    public CollectorRegistry(List<PriceCollector> collectorList) {
        this.collectors = collectorList.stream()
                .collect(Collectors.toMap(PriceCollector::sourceType, Function.identity()));
    }

    /** 按来源类型获取采集器 */
    public PriceCollector get(String sourceType) {
        PriceCollector collector = collectors.get(sourceType);
        if (collector == null) {
            throw new BusinessException("不支持的采集来源类型：" + sourceType);
        }
        return collector;
    }
}
