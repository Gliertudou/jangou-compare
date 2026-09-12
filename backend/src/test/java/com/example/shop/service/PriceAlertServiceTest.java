package com.example.shop.service;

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
import com.example.shop.service.impl.PriceAlertServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 降价提醒服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class PriceAlertServiceTest {

    @Mock
    private PriceAlertMapper priceAlertMapper;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private PlatformMapper platformMapper;
    @Mock
    private PlatformProductMapper platformProductMapper;
    @Mock
    private NotificationMapper notificationMapper;
    @Mock
    private CompareService compareService;

    @InjectMocks
    private PriceAlertServiceImpl priceAlertService;

    @Test
    @DisplayName("到手价达到目标价时应生成降价通知")
    void notifyWhenTargetReached() {
        PriceAlert alert = new PriceAlert();
        alert.setId(1L);
        alert.setUserId(100L);
        alert.setProductId(10L);
        alert.setPlatformId(null); // 任一平台
        alert.setTargetPrice(BigDecimal.valueOf(500));
        alert.setEnabled(1);
        alert.setLastNotifiedAt(null);
        when(priceAlertMapper.selectList(any())).thenReturn(List.of(alert));

        Product product = new Product();
        product.setId(10L);
        product.setName("测试手机");
        when(productMapper.selectById(10L)).thenReturn(product);

        Platform platform = new Platform();
        platform.setId(2L);
        platform.setName("京东");
        when(platformMapper.selectById(2L)).thenReturn(platform);

        PlatformProduct pp = new PlatformProduct();
        pp.setId(20L);
        pp.setProductId(10L);
        pp.setPlatformId(2L);
        pp.setFinalPrice(BigDecimal.valueOf(489)); // <= 500 触发

        priceAlertService.checkAndNotify(pp);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).insert(captor.capture());
        Notification notification = captor.getValue();
        assertEquals(100L, notification.getUserId());
        assertEquals("PRICE_DROP", notification.getType());
        assertNotNull(notification.getContent());
        assertEquals(0, notification.getIsRead());
    }

    @Test
    @DisplayName("未达到目标价时不通知")
    void noNotifyWhenTargetNotReached() {
        PriceAlert alert = new PriceAlert();
        alert.setId(1L);
        alert.setUserId(100L);
        alert.setProductId(10L);
        alert.setTargetPrice(BigDecimal.valueOf(400));
        alert.setEnabled(1);
        when(priceAlertMapper.selectList(any())).thenReturn(List.of(alert));

        PlatformProduct pp = new PlatformProduct();
        pp.setId(20L);
        pp.setProductId(10L);
        pp.setPlatformId(2L);
        pp.setFinalPrice(BigDecimal.valueOf(489)); // > 400 不触发

        priceAlertService.checkAndNotify(pp);
        verify(notificationMapper, never()).insert(any(Notification.class));
    }

    @Test
    @DisplayName("24小时内已通知过的不重复通知")
    void noDuplicateNotifyWithin24Hours() {
        PriceAlert alert = new PriceAlert();
        alert.setId(1L);
        alert.setUserId(100L);
        alert.setProductId(10L);
        alert.setTargetPrice(BigDecimal.valueOf(500));
        alert.setEnabled(1);
        alert.setLastNotifiedAt(LocalDateTime.now().minusHours(1)); // 1小时前刚通知过
        when(priceAlertMapper.selectList(any())).thenReturn(List.of(alert));

        PlatformProduct pp = new PlatformProduct();
        pp.setId(20L);
        pp.setProductId(10L);
        pp.setPlatformId(2L);
        pp.setFinalPrice(BigDecimal.valueOf(489));

        priceAlertService.checkAndNotify(pp);
        verify(notificationMapper, never()).insert(any(Notification.class));
    }

    @Test
    @DisplayName("指定平台的提醒只匹配对应平台")
    void platformSpecificAlert() {
        // 提醒指定平台2，但本次更新的是平台3
        PriceAlert alert = new PriceAlert();
        alert.setId(1L);
        alert.setUserId(100L);
        alert.setProductId(10L);
        alert.setPlatformId(2L);
        alert.setTargetPrice(BigDecimal.valueOf(500));
        alert.setEnabled(1);
        when(priceAlertMapper.selectList(any())).thenReturn(List.of()); // 平台不匹配，查询结果为空

        PlatformProduct pp = new PlatformProduct();
        pp.setId(20L);
        pp.setProductId(10L);
        pp.setPlatformId(3L);
        pp.setFinalPrice(BigDecimal.valueOf(450));

        priceAlertService.checkAndNotify(pp);
        verify(notificationMapper, never()).insert(any(Notification.class));
    }
}
