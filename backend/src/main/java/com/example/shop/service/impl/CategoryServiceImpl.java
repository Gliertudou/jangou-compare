package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.common.CacheConstants;
import com.example.shop.common.BusinessException;
import com.example.shop.common.CacheHelper;
import com.example.shop.dto.request.CategoryRequest;
import com.example.shop.entity.Category;
import com.example.shop.entity.Product;
import com.example.shop.mapper.CategoryMapper;
import com.example.shop.mapper.ProductMapper;
import com.example.shop.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 分类服务实现
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CacheHelper cacheHelper;

    @Override
    @SuppressWarnings("unchecked")
    public List<Category> listEnabled() {
        Object cached = cacheHelper.safeGet(CacheConstants.CATEGORY_LIST);
        if (cached instanceof List<?> list) {
            return (List<Category>) list;
        }
        List<Category> categories = categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .eq(Category::getStatus, 1)
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId));
        redisTemplate.opsForValue().set(CacheConstants.CATEGORY_LIST, categories,
                CacheConstants.TTL_CATEGORY_LIST, TimeUnit.MINUTES);
        return categories;
    }

    @Override
    public List<Category> adminList() {
        return categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId));
    }

    @Override
    public void adminCreate(CategoryRequest request) {
        Category category = new Category();
        applyRequest(category, request);
        categoryMapper.insert(category);
        evictCache();
    }

    @Override
    public void adminUpdate(Long id, CategoryRequest request) {
        Category category = requireCategory(id);
        applyRequest(category, request);
        categoryMapper.updateById(category);
        evictCache();
    }

    @Override
    public void adminDelete(Long id) {
        requireCategory(id);
        Long productCount = productMapper.selectCount(
                Wrappers.<Product>lambdaQuery().eq(Product::getCategoryId, id));
        if (productCount > 0) {
            throw new BusinessException("该分类下存在商品，无法删除");
        }
        categoryMapper.deleteById(id);
        evictCache();
    }

    private void applyRequest(Category category, CategoryRequest request) {
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setSort(request.getSort() == null ? 0 : request.getSort());
        category.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }

    private Category requireCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        return category;
    }

    private void evictCache() {
        redisTemplate.delete(CacheConstants.CATEGORY_LIST);
    }
}
