package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.OrderCreateRequest;
import com.example.shop.entity.Cart;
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
import com.example.shop.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 订单服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private CartMapper cartMapper;
    @Mock
    private CartItemMapper cartItemMapper;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(10L);
        product.setName("测试商品");
        product.setPrice(BigDecimal.valueOf(100));
        product.setStock(10);
        product.setStatus(1);
    }

    @Test
    @DisplayName("直接下单：金额计算与订单创建")
    void createOrderDirect() {
        when(productMapper.selectBatchIds(any())).thenReturn(List.of(product));
        when(productMapper.deductStock(10L, 2)).thenReturn(1);
        when(orderMapper.insert(any(Orders.class))).thenAnswer(inv -> {
            inv.getArgument(0, Orders.class).setId(1L);
            return 1;
        });

        OrderCreateRequest request = new OrderCreateRequest();
        OrderCreateRequest.OrderItemInput input = new OrderCreateRequest.OrderItemInput();
        input.setProductId(10L);
        input.setQuantity(2);
        request.setItems(List.of(input));
        request.setFromCart(false);

        Long orderId = orderService.create(100L, request);
        assertEquals(1L, orderId);
        verify(orderMapper).insert(any(Orders.class));
        verify(productMapper).deductStock(10L, 2);
    }

    @Test
    @DisplayName("库存不足时下单失败")
    void createOrderInsufficientStock() {
        when(productMapper.selectBatchIds(any())).thenReturn(List.of(product));
        when(productMapper.deductStock(10L, 20)).thenReturn(0); // 扣减失败

        OrderCreateRequest request = new OrderCreateRequest();
        OrderCreateRequest.OrderItemInput input = new OrderCreateRequest.OrderItemInput();
        input.setProductId(10L);
        input.setQuantity(20);
        request.setItems(List.of(input));
        request.setFromCart(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.create(100L, request));
        assertEquals("商品【测试商品】库存不足", ex.getMessage());
    }

    @Test
    @DisplayName("购物车结算：未勾选商品时下单失败")
    void createOrderFromEmptyCart() {
        Cart cart = new Cart();
        cart.setId(1L);
        cart.setUserId(100L);
        when(cartMapper.selectOne(any())).thenReturn(cart);
        when(cartItemMapper.selectList(any())).thenReturn(List.of());

        OrderCreateRequest request = new OrderCreateRequest();
        request.setItems(null);
        request.setFromCart(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.create(100L, request));
        assertEquals("请先勾选购物车中的商品", ex.getMessage());
    }

    @Test
    @DisplayName("模拟支付：生成成功支付记录并更新订单状态")
    void payOrder() {
        Orders order = new Orders();
        order.setId(1L);
        order.setUserId(100L);
        order.setOrderNo("SO2026091200001");
        order.setTotalAmount(BigDecimal.valueOf(200));
        order.setStatus("PENDING_PAYMENT");
        when(orderMapper.selectById(1L)).thenReturn(order);

        orderService.pay(100L, 1L);

        assertEquals("PAID", order.getStatus());
        verify(paymentMapper).insert(any(Payment.class));
        verify(orderMapper).updateById(order);
    }

    @Test
    @DisplayName("已支付订单不可重复支付")
    void payPaidOrderRejected() {
        Orders order = new Orders();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus("PAID");
        when(orderMapper.selectById(1L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.pay(100L, 1L));
    }

    @Test
    @DisplayName("取消订单应回滚库存")
    void cancelOrderRestoresStock() {
        Orders order = new Orders();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus("PENDING_PAYMENT");
        when(orderMapper.selectById(1L)).thenReturn(order);

        OrderItem item = new OrderItem();
        item.setProductId(10L);
        item.setQuantity(3);
        when(orderItemMapper.selectList(any())).thenReturn(List.of(item));

        orderService.cancel(100L, 1L);

        assertEquals("CANCELLED", order.getStatus());
        verify(productMapper).restoreStock(10L, 3);
    }

    @Test
    @DisplayName("不能支付他人订单")
    void payOthersOrderRejected() {
        Orders order = new Orders();
        order.setId(1L);
        order.setUserId(999L); // 他人订单
        when(orderMapper.selectById(1L)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.pay(100L, 1L));
    }
}
