package com.example.shop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.PaymentVO;
import com.example.shop.entity.Payment;
import com.example.shop.entity.User;
import com.example.shop.mapper.PaymentMapper;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 支付记录服务实现
 */
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    private final UserMapper userMapper;

    @Override
    public PageVO<PaymentVO> adminPage(long page, long size, String status, String orderNo) {
        Page<Payment> p = this.page(new Page<>(page, size),
                Wrappers.<Payment>lambdaQuery()
                        .eq(StrUtil.isNotBlank(status), Payment::getStatus, status)
                        .like(StrUtil.isNotBlank(orderNo), Payment::getOrderNo, orderNo)
                        .orderByDesc(Payment::getId));
        if (p.getRecords().isEmpty()) {
            return PageVO.of(p, payment -> toVO(payment, Map.of()));
        }
        Map<Long, String> usernameMap = userMapper.selectBatchIds(
                        p.getRecords().stream().map(Payment::getUserId).distinct().toList())
                .stream().collect(Collectors.toMap(User::getId, User::getUsername));
        return PageVO.of(p, payment -> toVO(payment, usernameMap));
    }

    private PaymentVO toVO(Payment payment, Map<Long, String> usernameMap) {
        PaymentVO vo = new PaymentVO();
        vo.setId(payment.getId());
        vo.setOrderId(payment.getOrderId());
        vo.setOrderNo(payment.getOrderNo());
        vo.setUserId(payment.getUserId());
        vo.setUsername(usernameMap.get(payment.getUserId()));
        vo.setAmount(payment.getAmount());
        vo.setStatus(payment.getStatus());
        vo.setPayMethod(payment.getPayMethod());
        vo.setPayTime(payment.getPayTime());
        vo.setCreatedAt(payment.getCreatedAt());
        return vo;
    }
}
