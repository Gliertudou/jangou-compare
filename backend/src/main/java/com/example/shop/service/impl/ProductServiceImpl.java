package com.example.shop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shop.common.CacheConstants;
import com.example.shop.common.BusinessException;
import com.example.shop.common.CacheHelper;
import com.example.shop.dto.request.ProductRequest;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.ProductVO;
import com.example.shop.entity.Category;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Platform;
import com.example.shop.entity.PlatformProduct;
import com.example.shop.entity.Product;
import com.example.shop.mapper.CategoryMapper;
import com.example.shop.mapper.OrderItemMapper;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.mapper.PlatformProductMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final PlatformProductMapper platformProductMapper;
    private final PlatformMapper platformMapper;
    private final OrderItemMapper orderItemMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CacheHelper cacheHelper;

    @Override
    public PageVO<ProductVO> userPage(long page, long size, Long categoryId, String keyword) {
        Page<Product> p = productMapper.selectPage(new Page<>(page, size),
                Wrappers.<Product>lambdaQuery()
                        .eq(Product::getStatus, 1)
                        .eq(categoryId != null, Product::getCategoryId, categoryId)
                        .like(StrUtil.isNotBlank(keyword), Product::getName, keyword)
                        .orderByDesc(Product::getId));
        return PageVO.of(p, product -> toVO(product, loadCompareInfo(List.of(product)).get(product.getId())));
    }

    @Override
    public ProductVO userDetail(Long id) {
        String cacheKey = CacheConstants.PRODUCT_DETAIL + id;
        Object cached = cacheHelper.safeGet(cacheKey);
        if (cached instanceof ProductVO vo) {
            return vo;
        }
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException(404, "商品不存在或已下架");
        }
        ProductVO vo = toVO(product, loadCompareInfo(List.of(product)).get(product.getId()));
        redisTemplate.opsForValue().set(cacheKey, vo, CacheConstants.TTL_PRODUCT_DETAIL, TimeUnit.MINUTES);
        return vo;
    }

    @Override
    public PageVO<Product> adminPage(long page, long size, Long categoryId, String keyword, Integer status) {
        Page<Product> p = productMapper.selectPage(new Page<>(page, size),
                Wrappers.<Product>lambdaQuery()
                        .eq(categoryId != null, Product::getCategoryId, categoryId)
                        .like(StrUtil.isNotBlank(keyword), Product::getName, keyword)
                        .eq(status != null, Product::getStatus, status)
                        .orderByDesc(Product::getId));
        return PageVO.of(p);
    }

    @Override
    public Product adminDetail(Long id) {
        return requireProduct(id);
    }

    @Override
    public void adminCreate(ProductRequest request) {
        requireCategory(request.getCategoryId());
        Product product = new Product();
        applyRequest(product, request);
        productMapper.insert(product);
    }

    @Override
    public void adminUpdate(Long id, ProductRequest request) {
        Product product = requireProduct(id);
        requireCategory(request.getCategoryId());
        applyRequest(product, request);
        productMapper.updateById(product);
        evictProductCache(id);
    }

    @Override
    public void adminDelete(Long id) {
        requireProduct(id);
        // 已被订单引用的商品不允许物理删除，建议改为下架
        Long orderRefCount = orderItemMapper.selectCount(
                Wrappers.<OrderItem>lambdaQuery().eq(OrderItem::getProductId, id));
        if (orderRefCount > 0) {
            throw new BusinessException("商品已被订单引用，请改为下架操作");
        }
        // 级联清理比价数据
        platformProductMapper.delete(
                Wrappers.<PlatformProduct>lambdaQuery().eq(PlatformProduct::getProductId, id));
        productMapper.deleteById(id);
        evictProductCache(id);
    }

    @Override
    public void evictProductCache(Long productId) {
        if (productId != null) {
            redisTemplate.delete(CacheConstants.PRODUCT_DETAIL + productId);
        }
    }

    /* ---------------- 内部方法 ---------------- */

    /** 商品 -> 视图 */
    private ProductVO toVO(Product product, CompareInfo compareInfo) {
        ProductVO vo = new ProductVO();
        vo.setId(product.getId());
        vo.setName(product.getName());
        vo.setCategoryId(product.getCategoryId());
        Category category = categoryMapper.selectById(product.getCategoryId());
        vo.setCategoryName(category != null ? category.getName() : null);
        vo.setImage(product.getImage());
        vo.setDescription(product.getDescription());
        vo.setPrice(product.getPrice());
        vo.setStock(product.getStock());
        vo.setStatus(product.getStatus());
        vo.setCreatedAt(product.getCreatedAt());
        if (compareInfo != null) {
            vo.setLowestFinalPrice(compareInfo.lowestFinalPrice());
            vo.setLowestPlatformName(compareInfo.lowestPlatformName());
            vo.setPlatformCount(compareInfo.platformCount());
        }
        return vo;
    }

    /**
     * 批量加载商品比价摘要（最低到手价、平台数），避免 N+1 查询
     */
    private Map<Long, CompareInfo> loadCompareInfo(List<Product> products) {
        if (products.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> productIds = products.stream().map(Product::getId).collect(Collectors.toSet());
        List<PlatformProduct> pps = platformProductMapper.selectList(
                Wrappers.<PlatformProduct>lambdaQuery()
                        .select(PlatformProduct::getProductId, PlatformProduct::getPlatformId,
                                PlatformProduct::getFinalPrice)
                        .in(PlatformProduct::getProductId, productIds)
                        .eq(PlatformProduct::getStatus, 1));
        if (pps.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, String> platformNames = platformMapper.selectBatchIds(
                        pps.stream().map(PlatformProduct::getPlatformId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Platform::getId, Platform::getName));

        // 按商品分组求最低到手价
        Map<Long, PlatformProduct> lowestMap = pps.stream()
                .collect(Collectors.toMap(PlatformProduct::getProductId, Function.identity(),
                        (a, b) -> a.getFinalPrice().compareTo(b.getFinalPrice()) <= 0 ? a : b));
        Map<Long, Long> countMap = pps.stream()
                .collect(Collectors.groupingBy(PlatformProduct::getProductId, Collectors.counting()));

        return lowestMap.keySet().stream().collect(Collectors.toMap(
                Function.identity(),
                pid -> {
                    PlatformProduct lowest = lowestMap.get(pid);
                    return new CompareInfo(lowest.getFinalPrice(),
                            platformNames.get(lowest.getPlatformId()),
                            countMap.get(pid).intValue());
                }));
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.getName());
        product.setCategoryId(request.getCategoryId());
        product.setImage(request.getImage());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }

    private Product requireProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return product;
    }

    private void requireCategory(Long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(404, "分类不存在");
        }
    }

    /** 比价摘要 */
    private record CompareInfo(BigDecimal lowestFinalPrice, String lowestPlatformName, int platformCount) {
    }
}
