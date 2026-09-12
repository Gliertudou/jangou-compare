package com.example.shop.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.OrderCreateRequest;
import com.example.shop.dto.vo.OrderItemVO;
import com.example.shop.dto.vo.OrderVO;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.entity.Cart;
import com.example.shop.entity.CartItem;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Orders;
import com.example.shop.entity.Payment;
import com.example.shop.entity.Product;
import com.example.shop.mapper.CartItemMapper;
import com.example.shop.mapper.CartMapper;
import com.example.shop.mapper.OrderItemMapper;
import com.example.shop.mapper.OrderMapper;
import com.example.shop.mapper.PaymentMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.mapper.UserMapper;
import com.example.shop.service.OrderService;
import com.example.shop.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    public static final String PENDING_PAYMENT = "PENDING_PAYMENT";
    public static final String PAID = "PAID";
    public static final String SHIPPED = "SHIPPED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final CartMapper cartMapper;
    private final CartItemMapper cartItemMapper;
    private final PaymentMapper paymentMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, OrderCreateRequest request) {
        // 1. 确定购买清单：直接指定 or 购物车勾选项
        Map<Long, Integer> quantityMap = new HashMap<>();
        boolean fromCart = (request.getItems() == null || request.getItems().isEmpty())
                && (request.getFromCart() == null || request.getFromCart());
        if (fromCart) {
            Cart cart = cartMapper.selectOne(Wrappers.<Cart>lambdaQuery().eq(Cart::getUserId, userId));
            if (cart != null) {
                List<CartItem> selectedItems = cartItemMapper.selectList(Wrappers.<CartItem>lambdaQuery()
                        .eq(CartItem::getCartId, cart.getId())
                        .eq(CartItem::getSelected, 1));
                selectedItems.forEach(i -> quantityMap.merge(i.getProductId(), i.getQuantity(), Integer::sum));
            }
            if (quantityMap.isEmpty()) {
                throw new BusinessException("请先勾选购物车中的商品");
            }
        } else {
            for (OrderCreateRequest.OrderItemInput input : request.getItems()) {
                if (input.getProductId() == null || input.getQuantity() == null || input.getQuantity() < 1) {
                    throw new BusinessException("订单商品参数不合法");
                }
                quantityMap.merge(input.getProductId(), input.getQuantity(), Integer::sum);
            }
            if (quantityMap.isEmpty()) {
                throw new BusinessException("订单商品不能为空");
            }
        }

        // 2. 校验商品并锁定库存
        List<Product> products = productMapper.selectBatchIds(quantityMap.keySet());
        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        for (Map.Entry<Long, Integer> entry : quantityMap.entrySet()) {
            Product product = productMap.get(entry.getKey());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException(404, "商品不存在或已下架，id=" + entry.getKey());
            }
        }
        for (Map.Entry<Long, Integer> entry : quantityMap.entrySet()) {
            int affected = productMapper.deductStock(entry.getKey(), entry.getValue());
            if (affected == 0) {
                Product product = productMap.get(entry.getKey());
                throw new BusinessException("商品【" + product.getName() + "】库存不足");
            }
        }

        // 3. 生成订单与订单项
        Orders order = new Orders();
        order.setOrderNo("SO" + LocalDateTime.now().format(ORDER_NO_FORMAT) + RandomUtil.randomNumbers(4));
        order.setUserId(userId);
        order.setStatus(PENDING_PAYMENT);
        order.setRemark(request.getRemark());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : quantityMap.entrySet()) {
            Product product = productMap.get(entry.getKey());
            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(entry.getValue()));
            total = total.add(subtotal);
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getImage());
            item.setPrice(product.getPrice());
            item.setQuantity(entry.getValue());
            item.setSubtotal(subtotal);
            orderItems.add(item);
        }
        order.setTotalAmount(total);
        orderMapper.insert(order);
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 4. 清空购物车中已购商品（购物车结算场景）
        if (fromCart) {
            Set<Long> boughtProductIds = quantityMap.keySet();
            cartItemMapper.delete(Wrappers.<CartItem>lambdaQuery()
                    .eq(CartItem::getCartId, getCartId(userId))
                    .in(CartItem::getProductId, boughtProductIds));
        }
        return order.getId();
    }

    @Override
    public PageVO<OrderVO> myOrders(Long userId, long page, long size, String status) {
        Page<Orders> p = orderMapper.selectPage(new Page<>(page, size),
                Wrappers.<Orders>lambdaQuery()
                        .eq(Orders::getUserId, userId)
                        .eq(status != null && !status.isBlank(), Orders::getStatus, status)
                        .orderByDesc(Orders::getId));
        return PageVO.of(p, order -> toVO(order, false));
    }

    @Override
    public OrderVO detail(Long userId, Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        return toVO(order, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long userId, Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不可支付");
        }
        // 模拟支付：创建支付记录并立即成功
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setOrderNo(order.getOrderNo());
        payment.setUserId(userId);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("SUCCESS");
        payment.setPayMethod("MOCK");
        payment.setPayTime(LocalDateTime.now());
        paymentMapper.insert(payment);

        order.setStatus(PAID);
        orderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long orderId) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException("仅待支付订单可以取消");
        }
        restoreStock(order.getId());
        order.setStatus(CANCELLED);
        orderMapper.updateById(order);
        // 关闭未完成支付单
        Payment pending = paymentMapper.selectOne(Wrappers.<Payment>lambdaQuery()
                .eq(Payment::getOrderId, orderId)
                .eq(Payment::getStatus, "PENDING"));
        if (pending != null) {
            pending.setStatus("CANCELLED");
            paymentMapper.updateById(pending);
        }
    }

    @Override
    public PageVO<OrderVO> adminPage(long page, long size, String status, String orderNo) {
        Page<Orders> p = orderMapper.selectPage(new Page<>(page, size),
                Wrappers.<Orders>lambdaQuery()
                        .eq(status != null && !status.isBlank(), Orders::getStatus, status)
                        .like(orderNo != null && !orderNo.isBlank(), Orders::getOrderNo, orderNo)
                        .orderByDesc(Orders::getId));
        return PageVO.of(p, order -> toVO(order, false));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUpdateStatus(Long orderId, String status) {
        Orders order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        String current = order.getStatus();
        boolean valid = switch (status) {
            case SHIPPED -> PAID.equals(current);
            case COMPLETED -> SHIPPED.equals(current);
            case CANCELLED -> PENDING_PAYMENT.equals(current);
            default -> false;
        };
        if (!valid) {
            throw new BusinessException("不允许从 " + current + " 变更为 " + status);
        }
        if (CANCELLED.equals(status)) {
            restoreStock(orderId);
        }
        order.setStatus(status);
        orderMapper.updateById(order);
    }

    /* ---------------- 内部方法 ---------------- */

    private Long getCartId(Long userId) {
        Cart cart = cartMapper.selectOne(Wrappers.<Cart>lambdaQuery().eq(Cart::getUserId, userId));
        return cart != null ? cart.getId() : -1L;
    }

    private void restoreStock(Long orderId) {
        List<OrderItem> items = orderItemMapper.selectList(
                Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            productMapper.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    /** 订单实体 -> 视图 */
    private OrderVO toVO(Orders order, boolean withItems) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        User user = userMapper.selectById(order.getUserId());
        vo.setUsername(user != null ? user.getUsername() : null);
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setRemark(order.getRemark());
        vo.setCreatedAt(order.getCreatedAt());
        // 支付时间取成功支付的支付单
        Payment payment = paymentMapper.selectOne(Wrappers.<Payment>lambdaQuery()
                .eq(Payment::getOrderId, order.getId())
                .eq(Payment::getStatus, "SUCCESS")
                .last("LIMIT 1"));
        vo.setPayTime(payment != null ? payment.getPayTime() : null);

        List<OrderItem> items = orderItemMapper.selectList(
                Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getOrderId, order.getId()));
        vo.setItemCount(items.stream().mapToInt(OrderItem::getQuantity).sum());
        if (!items.isEmpty()) {
            OrderItem first = items.get(0);
            vo.setFirstImage(first.getProductImage());
            vo.setSummary(items.size() == 1
                    ? first.getProductName()
                    : first.getProductName() + " 等" + items.size() + "件");
        }
        if (withItems) {
            vo.setItems(items.stream().map(item -> {
                OrderItemVO itemVo = new OrderItemVO();
                itemVo.setProductId(item.getProductId());
                itemVo.setProductName(item.getProductName());
                itemVo.setImage(item.getProductImage());
                itemVo.setPrice(item.getPrice());
                itemVo.setQuantity(item.getQuantity());
                itemVo.setSubtotal(item.getSubtotal());
                return itemVo;
            }).toList());
        }
        return vo;
    }
}
