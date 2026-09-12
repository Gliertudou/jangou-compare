package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.PriceAlertRequest;
import com.example.shop.dto.request.PriceAlertUpdateRequest;
import com.example.shop.dto.vo.PlatformPriceVO;
import com.example.shop.dto.vo.PriceAlertVO;
import com.example.shop.entity.Notification;
import com.example.shop.entity.Platform;
import com.example.shop.entity.PlatformProduct;
import com.example.shop.entity.PriceAlert;
import com.example.shop.entity.Product;
import com.example.shop.mapper.NotificationMapper;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.mapper.PlatformProductMapper;
import com.example.shop.mapper.PriceAlertMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.CompareService;
import com.example.shop.service.PriceAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 降价提醒服务实现
 */
@Service
@RequiredArgsConstructor
public class PriceAlertServiceImpl implements PriceAlertService {

    /** 同一提醒的最小重复通知间隔：24 小时 */
    private static final int NOTIFY_INTERVAL_HOURS = 24;

    private final PriceAlertMapper priceAlertMapper;
    private final ProductMapper productMapper;
    private final PlatformMapper platformMapper;
    private final PlatformProductMapper platformProductMapper;
    private final NotificationMapper notificationMapper;
    private final CompareService compareService;

    @Override
    public void set(Long userId, PriceAlertRequest request) {
        Product product = productMapper.selectById(request.getProductId());
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (request.getPlatformId() != null
                && platformMapper.selectById(request.getPlatformId()) == null) {
            throw new BusinessException(404, "平台不存在");
        }
        PriceAlert exist = priceAlertMapper.selectOne(Wrappers.<PriceAlert>lambdaQuery()
                .eq(PriceAlert::getUserId, userId)
                .eq(PriceAlert::getProductId, request.getProductId())
                .eq(request.getPlatformId() != null, PriceAlert::getPlatformId, request.getPlatformId())
                .isNull(request.getPlatformId() == null, PriceAlert::getPlatformId));
        if (exist != null) {
            exist.setTargetPrice(request.getTargetPrice());
            exist.setEnabled(1);
            priceAlertMapper.updateById(exist);
            return;
        }
        PriceAlert alert = new PriceAlert();
        alert.setUserId(userId);
        alert.setProductId(request.getProductId());
        alert.setPlatformId(request.getPlatformId());
        alert.setTargetPrice(request.getTargetPrice());
        alert.setEnabled(1);
        priceAlertMapper.insert(alert);
    }

    @Override
    public List<PriceAlertVO> myAlerts(Long userId, Long productId) {
        List<PriceAlert> alerts = priceAlertMapper.selectList(Wrappers.<PriceAlert>lambdaQuery()
                .eq(PriceAlert::getUserId, userId)
                .eq(productId != null, PriceAlert::getProductId, productId)
                .orderByDesc(PriceAlert::getId));
        if (alerts.isEmpty()) {
            return List.of();
        }
        Map<Long, Product> productMap = productMapper.selectBatchIds(
                        alerts.stream().map(PriceAlert::getProductId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, String> platformNames = platformMapper.selectList(Wrappers.<Platform>lambdaQuery())
                .stream().collect(Collectors.toMap(Platform::getId, Platform::getName));

        return alerts.stream().map(alert -> {
            PriceAlertVO vo = new PriceAlertVO();
            vo.setId(alert.getId());
            vo.setProductId(alert.getProductId());
            Product product = productMap.get(alert.getProductId());
            vo.setProductName(product != null ? product.getName() : null);
            vo.setImage(product != null ? product.getImage() : null);
            vo.setPlatformId(alert.getPlatformId());
            vo.setPlatformName(platformNames.get(alert.getPlatformId()));
            vo.setTargetPrice(alert.getTargetPrice());
            vo.setEnabled(alert.getEnabled() != null && alert.getEnabled() == 1);
            vo.setLastNotifiedAt(alert.getLastNotifiedAt());
            vo.setCreatedAt(alert.getCreatedAt());
            // 当前价格：指定平台用该平台价格，否则取全平台最低
            if (alert.getPlatformId() != null) {
                PlatformProduct pp = platformProductMapper.selectOne(
                        Wrappers.<PlatformProduct>lambdaQuery()
                                .eq(PlatformProduct::getProductId, alert.getProductId())
                                .eq(PlatformProduct::getPlatformId, alert.getPlatformId())
                                .eq(PlatformProduct::getStatus, 1));
                if (pp != null) {
                    vo.setCurrentFinalPrice(pp.getFinalPrice());
                    vo.setCurrentPlatformName(platformNames.get(pp.getPlatformId()));
                }
            } else {
                try {
                    PlatformPriceVO lowest = compareService.lowest(alert.getProductId());
                    vo.setCurrentFinalPrice(lowest.getFinalPrice());
                    vo.setCurrentPlatformName(lowest.getPlatformName());
                } catch (BusinessException ignored) {
                    // 商品暂无比价数据
                }
            }
            return vo;
        }).toList();
    }

    @Override
    public void update(Long userId, Long alertId, PriceAlertUpdateRequest request) {
        PriceAlert alert = requireOwnedAlert(userId, alertId);
        if (request.getTargetPrice() != null) {
            alert.setTargetPrice(request.getTargetPrice());
        }
        if (request.getEnabled() != null) {
            alert.setEnabled(request.getEnabled());
        }
        priceAlertMapper.updateById(alert);
    }

    @Override
    public void remove(Long userId, Long alertId) {
        PriceAlert alert = requireOwnedAlert(userId, alertId);
        priceAlertMapper.deleteById(alert.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndNotify(PlatformProduct platformProduct) {
        // 查询该商品所有启用的提醒：任一平台 或 指定该平台
        List<PriceAlert> alerts = priceAlertMapper.selectList(Wrappers.<PriceAlert>lambdaQuery()
                .eq(PriceAlert::getProductId, platformProduct.getProductId())
                .eq(PriceAlert::getEnabled, 1)
                .and(w -> w.isNull(PriceAlert::getPlatformId)
                        .or().eq(PriceAlert::getPlatformId, platformProduct.getPlatformId())));
        if (alerts.isEmpty()) {
            return;
        }
        LocalDateTime notifyThreshold = LocalDateTime.now().minusHours(NOTIFY_INTERVAL_HOURS);
        for (PriceAlert alert : alerts) {
            if (platformProduct.getFinalPrice().compareTo(alert.getTargetPrice()) > 0) {
                continue; // 未达到目标价
            }
            // 24 小时内已通知过则跳过，避免重复通知
            if (alert.getLastNotifiedAt() != null && alert.getLastNotifiedAt().isAfter(notifyThreshold)) {
                continue;
            }
            Product product = productMapper.selectById(alert.getProductId());
            Platform platform = platformMapper.selectById(platformProduct.getPlatformId());
            String productName = product != null ? product.getName() : "商品";
            String platformName = platform != null ? platform.getName() : "平台";

            Notification notification = new Notification();
            notification.setUserId(alert.getUserId());
            notification.setType("PRICE_DROP");
            notification.setTitle("降价提醒");
            notification.setContent(String.format(
                    "您关注的【%s】在 %s 的到手价已降至 ¥%s，低于您的目标价 ¥%s，快去看看吧！",
                    productName, platformName,
                    platformProduct.getFinalPrice().toPlainString(),
                    alert.getTargetPrice().toPlainString()));
            notification.setIsRead(0);
            notificationMapper.insert(notification);

            alert.setLastNotifiedAt(LocalDateTime.now());
            priceAlertMapper.updateById(alert);
        }
    }

    private PriceAlert requireOwnedAlert(Long userId, Long alertId) {
        PriceAlert alert = priceAlertMapper.selectById(alertId);
        if (alert == null || !alert.getUserId().equals(userId)) {
            throw new BusinessException(404, "降价提醒不存在");
        }
        return alert;
    }
}
