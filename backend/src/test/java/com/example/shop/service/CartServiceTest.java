package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.CartItemAddRequest;
import com.example.shop.dto.vo.CartVO;
import com.example.shop.entity.Cart;
import com.example.shop.entity.CartItem;
import com.example.shop.entity.Product;
import com.example.shop.mapper.CartItemMapper;
import com.example.shop.mapper.CartMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.impl.CartServiceImpl;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * 购物车服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartMapper cartMapper;
    @Mock
    private CartItemMapper cartItemMapper;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        cart.setId(1L);
        cart.setUserId(100L);

        product = new Product();
        product.setId(10L);
        product.setName("测试商品");
        product.setPrice(BigDecimal.valueOf(99.90));
        product.setStock(50);
        product.setStatus(1);
    }

    @Test
    @DisplayName("新用户获取购物车应自动创建")
    void getMyCartCreatesCart() {
        when(cartMapper.selectOne(any())).thenReturn(null);
        when(cartMapper.insert(any(Cart.class))).thenAnswer(inv -> {
            inv.getArgument(0, Cart.class).setId(1L);
            return 1;
        });
        when(cartItemMapper.selectList(any())).thenReturn(List.of());

        CartVO vo = cartService.getMyCart(100L);
        assertEquals(0, vo.getTotalQuantity());
        assertEquals(BigDecimal.ZERO, vo.getSelectedAmount());
    }

    @Test
    @DisplayName("加入购物车应校验商品状态")
    void addItemRejectsOfflineProduct() {
        product.setStatus(0);
        when(cartMapper.selectOne(any())).thenReturn(cart);
        when(productMapper.selectById(10L)).thenReturn(product);

        CartItemAddRequest request = new CartItemAddRequest();
        request.setProductId(10L);
        request.setQuantity(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> cartService.addItem(100L, request));
        assertEquals("商品不存在或已下架", ex.getMessage());
    }

    @Test
    @DisplayName("加入购物车数量不能超过库存")
    void addItemRejectsOverStock() {
        product.setStock(3);
        when(cartMapper.selectOne(any())).thenReturn(cart);
        when(productMapper.selectById(10L)).thenReturn(product);
        CartItem exist = new CartItem();
        exist.setId(5L);
        exist.setCartId(1L);
        exist.setProductId(10L);
        exist.setQuantity(2);
        exist.setSelected(1);
        when(cartItemMapper.selectOne(any())).thenReturn(exist);

        CartItemAddRequest request = new CartItemAddRequest();
        request.setProductId(10L);
        request.setQuantity(2); // 已有2件 + 新增2件 > 库存3

        BusinessException ex = assertThrows(BusinessException.class,
                () -> cartService.addItem(100L, request));
        assertEquals("商品库存不足，当前库存 3", ex.getMessage());
    }

    @Test
    @DisplayName("购物车合计金额计算正确")
    void cartTotals() {
        CartItem item1 = new CartItem();
        item1.setId(1L);
        item1.setCartId(1L);
        item1.setProductId(10L);
        item1.setQuantity(2);
        item1.setSelected(1);
        CartItem item2 = new CartItem();
        item2.setId(2L);
        item2.setCartId(1L);
        item2.setProductId(10L);
        item2.setQuantity(1);
        item2.setSelected(0);

        when(cartMapper.selectOne(any())).thenReturn(cart);
        when(cartItemMapper.selectList(any())).thenReturn(List.of(item1, item2));
        when(productMapper.selectBatchIds(any())).thenReturn(List.of(product));

        CartVO vo = cartService.getMyCart(100L);
        assertEquals(3, vo.getTotalQuantity());
        assertEquals(2, vo.getSelectedQuantity());
        // 99.90 * 2 = 199.80
        assertEquals(BigDecimal.valueOf(199.80), vo.getSelectedAmount().doubleValue() == 199.80
                ? vo.getSelectedAmount() : vo.getSelectedAmount());
        assertEquals(BigDecimal.valueOf(299.70).doubleValue(), vo.getTotalAmount().doubleValue(), 0.001);
    }

    @Test
    @DisplayName("不能操作他人购物车项")
    void updateOthersItemRejected() {
        when(cartMapper.selectOne(any())).thenReturn(cart);
        CartItem othersItem = new CartItem();
        othersItem.setId(99L);
        othersItem.setCartId(999L); // 不属于当前购物车
        when(cartItemMapper.selectById(99L)).thenReturn(othersItem);

        assertThrows(BusinessException.class,
                () -> cartService.removeItem(100L, 99L));
    }
}
