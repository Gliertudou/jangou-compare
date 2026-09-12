package com.example.shop.service;

import com.example.shop.dto.request.PriceAlertRequest;
import com.example.shop.dto.request.PriceAlertUpdateRequest;
import com.example.shop.dto.vo.PriceAlertVO;
import com.example.shop.entity.PlatformProduct;

import java.util.List;

/**
 * 降价提醒服务
 */
public interface PriceAlertService {

    /** 设置提醒（同一用户+商品+平台视为同一条，存在则更新） */
    void set(Long userId, PriceAlertRequest request);

    /** 我的提醒列表，productId 可选过滤 */
    List<PriceAlertVO> myAlerts(Long userId, Long productId);

    void update(Long userId, Long alertId, PriceAlertUpdateRequest request);

    void remove(Long userId, Long alertId);

    /**
     * 采集流水线回调：平台商品价格更新后检查提醒，满足条件则生成站内通知
     *
     * @param platformProduct 本次更新的平台商品（含新到手价）
     */
    void checkAndNotify(PlatformProduct platformProduct);
}
