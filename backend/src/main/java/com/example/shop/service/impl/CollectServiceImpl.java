package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.collector.CollectorRegistry;
import com.example.shop.collector.PriceCollector;
import com.example.shop.collector.PriceData;
import com.example.shop.entity.CollectLog;
import com.example.shop.entity.CollectTask;
import com.example.shop.entity.Platform;
import com.example.shop.entity.PlatformProduct;
import com.example.shop.entity.PriceHistory;
import com.example.shop.mapper.CollectLogMapper;
import com.example.shop.mapper.CollectTaskMapper;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.mapper.PlatformProductMapper;
import com.example.shop.mapper.PriceHistoryMapper;
import com.example.shop.service.CollectService;
import com.example.shop.service.CompareService;
import com.example.shop.service.PriceAlertService;
import com.example.shop.service.ProductService;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 采集执行服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CollectServiceImpl implements CollectService {

    private final CollectTaskMapper collectTaskMapper;
    private final CollectLogMapper collectLogMapper;
    private final PlatformMapper platformMapper;
    private final PlatformProductMapper platformProductMapper;
    private final PriceHistoryMapper priceHistoryMapper;
    private final CollectorRegistry collectorRegistry;
    private final PriceAlertService priceAlertService;
    private final CompareService compareService;
    private final ProductService productService;

    /** 采集执行线程池（超时控制用） */
    private final ExecutorService collectExecutor = Executors.newFixedThreadPool(4);

    @Override
    public void runTask(Long taskId, boolean manual) {
        long start = System.currentTimeMillis();
        CollectTask task = collectTaskMapper.selectById(taskId);
        if (task == null) {
            log.warn("采集任务不存在: {}", taskId);
            return;
        }
        Platform platform = platformMapper.selectById(task.getPlatformId());
        if (platform == null) {
            saveLog(task, null, "FAILED", "任务关联的平台不存在", 0, System.currentTimeMillis() - start);
            return;
        }

        int successCount = 0;
        int failCount = 0;
        StringBuilder failMessage = new StringBuilder();
        Set<Long> productIds = new HashSet<>();
        Set<Long> platformProductIds = new HashSet<>();

        try {
            PriceCollector collector = collectorRegistry.get(platform.getSourceType());
            List<PlatformProduct> items = platformProductMapper.selectList(
                    Wrappers.<PlatformProduct>lambdaQuery()
                            .eq(PlatformProduct::getPlatformId, task.getPlatformId())
                            .eq(PlatformProduct::getStatus, 1));
            if (items.isEmpty()) {
                saveLog(task, platform, "SUCCESS", "该平台下暂无待采集商品", 0, System.currentTimeMillis() - start);
                touchTask(task, System.currentTimeMillis() - start);
                return;
            }

            int maxRetry = task.getRetryCount() == null ? 0 : task.getRetryCount();
            int timeoutSeconds = task.getTimeoutSeconds() == null ? 30 : task.getTimeoutSeconds();

            for (PlatformProduct item : items) {
                boolean ok = false;
                Exception lastError = null;
                for (int attempt = 0; attempt <= maxRetry && !ok; attempt++) {
                    try {
                        PriceData data = collectWithTimeout(collector, item, timeoutSeconds);
                        applyPrice(item, data, platform);
                        ok = true;
                    } catch (Exception e) {
                        lastError = e;
                    }
                }
                if (ok) {
                    successCount++;
                    productIds.add(item.getProductId());
                    platformProductIds.add(item.getId());
                } else {
                    failCount++;
                    if (failMessage.length() > 0) {
                        failMessage.append("; ");
                    }
                    failMessage.append("商品映射[").append(item.getId()).append("]采集失败: ")
                            .append(lastError == null ? "未知错误" : lastError.getMessage());
                }
            }

            // 降价提醒检查 + 缓存清除
            for (Long platformProductId : platformProductIds) {
                PlatformProduct updated = platformProductMapper.selectById(platformProductId);
                if (updated != null) {
                    priceAlertService.checkAndNotify(updated);
                }
            }
            for (Long productId : productIds) {
                productService.evictProductCache(productId);
                compareService.evictCompareCache(productId, null);
            }
            for (Long platformProductId : platformProductIds) {
                compareService.evictCompareCache(null, platformProductId);
            }

            String status = failCount == 0 ? "SUCCESS" : (successCount == 0 ? "FAILED" : "SUCCESS");
            String message = failCount == 0
                    ? "采集成功 " + successCount + " 条"
                    : "采集 " + items.size() + " 条，成功 " + successCount + " 条，失败 " + failCount + " 条：" + failMessage;
            saveLog(task, platform, status, message, successCount, System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("采集任务执行异常: taskId={}", taskId, e);
            saveLog(task, platform, "FAILED", "任务执行异常: " + e.getMessage(), successCount,
                    System.currentTimeMillis() - start);
        } finally {
            touchTask(task, System.currentTimeMillis() - start);
        }
    }

    /** 带超时的单条采集 */
    private PriceData collectWithTimeout(PriceCollector collector, PlatformProduct item, int timeoutSeconds)
            throws Exception {
        CompletableFuture<PriceData> future = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return collector.collect(item);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }, collectExecutor);
        try {
            return future.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new IllegalStateException("采集超时（>" + timeoutSeconds + "s）");
        }
    }

    /** 应用新价格：写历史 + 更新平台商品 */
    private void applyPrice(PlatformProduct item, PriceData data, Platform platform) {
        BigDecimal finalPrice = data.getPrice()
                .add(data.getShippingFee())
                .subtract(data.getCouponAmount());
        if (finalPrice.compareTo(BigDecimal.valueOf(0.01)) < 0) {
            finalPrice = BigDecimal.valueOf(0.01);
        }
        LocalDateTime now = LocalDateTime.now();
        // 写入历史价格
        PriceHistory history = new PriceHistory();
        history.setPlatformProductId(item.getId());
        history.setPrice(data.getPrice());
        history.setShippingFee(data.getShippingFee());
        history.setCouponAmount(data.getCouponAmount());
        history.setFinalPrice(finalPrice);
        history.setCapturedAt(now);
        priceHistoryMapper.insert(history);
        // 更新平台商品当前价格
        item.setCurrentPrice(data.getPrice());
        item.setShippingFee(data.getShippingFee());
        item.setCouponAmount(data.getCouponAmount());
        item.setFinalPrice(finalPrice);
        item.setUpdateTime(now);
        platformProductMapper.updateById(item);
    }

    private void saveLog(CollectTask task, Platform platform, String status, String message,
                         int itemsCount, long costMs) {
        CollectLog collectLog = new CollectLog();
        collectLog.setTaskId(task.getId());
        collectLog.setPlatformId(task.getPlatformId());
        collectLog.setStatus(status);
        collectLog.setMessage(message != null && message.length() > 480 ? message.substring(0, 480) : message);
        collectLog.setItemsCount(itemsCount);
        collectLog.setCostMs(costMs);
        collectLogMapper.insert(collectLog);
    }

    private void touchTask(CollectTask task, long costMs) {
        task.setLastRunTime(LocalDateTime.now());
        collectTaskMapper.updateById(task);
    }

    @PreDestroy
    public void shutdown() {
        collectExecutor.shutdown();
    }
}
