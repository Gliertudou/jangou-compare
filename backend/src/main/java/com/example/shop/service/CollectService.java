package com.example.shop.service;

/**
 * 采集执行服务：单次采集任务的完整流水线
 */
public interface CollectService {

    /**
     * 执行采集任务：
     * 1. 调用对应 PriceCollector 采集价格
     * 2. 计算到手价，写入 price_history
     * 3. 更新 platform_product 当前价格
     * 4. 检查降价提醒并生成通知
     * 5. 清除相关缓存
     * 6. 写入 collect_log 并更新任务时间
     *
     * @param taskId 任务 ID
     * @param manual 是否为后台手动触发
     */
    void runTask(Long taskId, boolean manual);
}
