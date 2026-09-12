package com.example.shop.collector;

import com.example.shop.entity.PlatformProduct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 有限公开页面采集器（预留实现，默认关闭）
 * <p>
 * 仅允许访问完全公开、robots.txt 允许且平台条款许可的页面。
 * 禁止实现登录绕过、验证码识别、代理池、反反爬等任何手段。
 * 出于合规考虑，本演示项目默认关闭该采集器。
 */
@Slf4j
@Component
public class PublicPagePriceCollector implements PriceCollector {

    @Override
    public String sourceType() {
        return "PUBLIC_PAGE";
    }

    @Override
    public PriceData collect(PlatformProduct platformProduct) {
        // 合规考虑：默认关闭，如需启用请先确认目标页面 robots.txt 与平台条款
        throw new UnsupportedOperationException(
                "公开页面采集器默认关闭：启用前必须确认目标页面 robots.txt 允许抓取且符合平台条款");
    }
}
