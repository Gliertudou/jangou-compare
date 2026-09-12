package com.example.shop.service;

import com.example.shop.dto.request.CategoryRequest;
import com.example.shop.entity.Category;

import java.util.List;

/**
 * 分类服务
 */
public interface CategoryService {

    /** 用户端：启用的分类列表（带缓存） */
    List<Category> listEnabled();

    /** 后台：全部分类 */
    List<Category> adminList();

    void adminCreate(CategoryRequest request);

    void adminUpdate(Long id, CategoryRequest request);

    void adminDelete(Long id);
}
