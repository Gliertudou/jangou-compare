package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.CartItemAddRequest;
import com.example.shop.dto.request.CartItemUpdateRequest;
import com.example.shop.dto.vo.CartItemVO;
import com.example.shop.dto.vo.CartVO;
import com.example.shop.entity.Cart;
import com.example.shop.entity.CartItem;
import com.example.shop.entity.Product;
import com.example.shop.mapper.CartItemMapper;
import com.example.shop.mapper.CartMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 购物车服务实现
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    @Override
    public CartVO getMyCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return buildCartVO(cart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CartVO addItem(Long userId, CartItemAddRequest request) {
        Cart cart = getOrCreateCart(userId);
        Product product = productMapper.selectById(request.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException(404, "商品不存在或已下架");
        }
        CartItem exist = cartItemMapper.selectOne(Wrappers.<CartItem>lambdaQuery()
                .eq(CartItem::getCartId, cart.getId())
                .eq(CartItem::getProductId, product.getId()));
        int newQuantity = request.getQuantity() + (exist != null ? exist.getQuantity() : 0);
        if (newQuantity > product.getStock()) {
            throw new BusinessException("商品库存不足，当前库存 " + product.getStock());
        }
        if (exist != null) {
            exist.setQuantity(newQuantity);
            exist.setSelected(1);
            cartItemMapper.updateById(exist);
        } else {
            CartItem item = new CartItem();
            item.setCartId(cart.getId());
            item.setProductId(product.getId());
            item.setQuantity(newQuantity);
            item.setSelected(1);
            cartItemMapper.insert(item);
        }
        return buildCartVO(cart);
    }

    @Override
    public CartVO updateItem(Long userId, Long itemId, CartItemUpdateRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = requireOwnedItem(cart.getId(), itemId);
        if (request.getQuantity() != null) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) {
                throw new BusinessException(404, "商品不存在");
            }
            if (request.getQuantity() > product.getStock()) {
                throw new BusinessException("商品库存不足，当前库存 " + product.getStock());
            }
            item.setQuantity(request.getQuantity());
        }
        if (request.getSelected() != null) {
            item.setSelected(request.getSelected());
        }
        cartItemMapper.updateById(item);
        return buildCartVO(cart);
    }

    @Override
    public CartVO removeItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = requireOwnedItem(cart.getId(), itemId);
        cartItemMapper.deleteById(item.getId());
        return buildCartVO(cart);
    }

    /* ---------------- 内部方法 ---------------- */

    private Cart getOrCreateCart(Long userId) {
        Cart cart = cartMapper.selectOne(Wrappers.<Cart>lambdaQuery().eq(Cart::getUserId, userId));
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cartMapper.insert(cart);
        }
        return cart;
    }

    private CartItem requireOwnedItem(Long cartId, Long itemId) {
        CartItem item = cartItemMapper.selectById(itemId);
        if (item == null || !item.getCartId().equals(cartId)) {
            throw new BusinessException(404, "购物车项不存在");
        }
        return item;
    }

    /** 组装购物车视图（含商品信息与合计） */
    private CartVO buildCartVO(Cart cart) {
        List<CartItem> items = cartItemMapper.selectList(Wrappers.<CartItem>lambdaQuery()
                .eq(CartItem::getCartId, cart.getId())
                .orderByDesc(CartItem::getId));
        CartVO vo = new CartVO();
        vo.setId(cart.getId());
        if (items.isEmpty()) {
            vo.setItems(List.of());
            vo.setTotalQuantity(0);
            vo.setTotalAmount(BigDecimal.ZERO);
            vo.setSelectedQuantity(0);
            vo.setSelectedAmount(BigDecimal.ZERO);
            return vo;
        }
        Map<Long, Product> productMap = productMapper.selectBatchIds(
                        items.stream().map(CartItem::getProductId).toList())
                .stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        List<CartItemVO> itemVos = items.stream().map(item -> {
            Product product = productMap.get(item.getProductId());
            CartItemVO itemVo = new CartItemVO();
            itemVo.setId(item.getId());
            itemVo.setProductId(item.getProductId());
            itemVo.setProductName(product != null ? product.getName() : "商品已失效");
            itemVo.setImage(product != null ? product.getImage() : null);
            itemVo.setPrice(product != null ? product.getPrice() : BigDecimal.ZERO);
            itemVo.setQuantity(item.getQuantity());
            itemVo.setSelected(item.getSelected() != null && item.getSelected() == 1);
            itemVo.setStock(product != null ? product.getStock() : 0);
            itemVo.setSubtotal(itemVo.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
            return itemVo;
        }).toList();

        vo.setItems(itemVos);
        vo.setTotalQuantity(itemVos.stream().mapToInt(CartItemVO::getQuantity).sum());
        vo.setTotalAmount(sum(itemVos, false));
        vo.setSelectedQuantity(itemVos.stream()
                .filter(CartItemVO::getSelected)
                .mapToInt(CartItemVO::getQuantity).sum());
        vo.setSelectedAmount(sum(itemVos, true));
        return vo;
    }

    private BigDecimal sum(List<CartItemVO> items, boolean onlySelected) {
        return items.stream()
                .filter(i -> !onlySelected || i.getSelected())
                .map(CartItemVO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
