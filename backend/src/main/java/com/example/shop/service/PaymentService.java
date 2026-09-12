package com.example.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.PaymentVO;
import com.example.shop.entity.Payment;

/**
 * 支付记录服务
 */
public interface PaymentService extends IService<Payment> {

    /** 后台支付记录分页 */
    PageVO<PaymentVO> adminPage(long page, long size, String status, String orderNo);
}
