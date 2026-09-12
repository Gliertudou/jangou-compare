package com.example.shop.service.impl;

import com.example.shop.dto.vo.DashboardVO;
import com.example.shop.mapper.OrderMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.StatsMapper;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 数据看板服务实现
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final StatsMapper statsMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;

    @Override
    public DashboardVO stats() {
        DashboardVO vo = new DashboardVO();
        Double totalSales = statsMapper.sumTotalSales();
        vo.setTotalSales(totalSales == null ? BigDecimal.ZERO : BigDecimal.valueOf(totalSales));
        vo.setTotalOrders(orderMapper.selectCount(null));
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setTotalProducts(productMapper.selectCount(null));
        vo.setSalesTrend(statsMapper.selectSalesTrend(30));
        vo.setOrderStatus(statsMapper.selectOrderStatus());
        vo.setTopProducts(statsMapper.selectTopProducts(8));
        return vo;
    }
}
