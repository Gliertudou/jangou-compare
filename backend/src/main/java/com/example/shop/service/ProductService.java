package com.example.shop.service;

import com.example.shop.dto.request.ProductRequest;
import com.example.shop.dto.vo.PageVO;
import com.example.shop.dto.vo.ProductVO;
import com.example.shop.entity.Product;

/**
 * 商品服务
 */
public interface ProductService {

    /** 用户端商品分页（仅上架，附带最低到手价/平台数） */
    PageVO<ProductVO> userPage(long page, long size, Long categoryId, String keyword);

    /** 用户端商品详情（带缓存） */
    ProductVO userDetail(Long id);

    /* ---- 后台管理 ---- */

    PageVO<Product> adminPage(long page, long size, Long categoryId, String keyword, Integer status);

    Product adminDetail(Long id);

    void adminCreate(ProductRequest request);

    void adminUpdate(Long id, ProductRequest request);

    void adminDelete(Long id);

    /** 清除商品相关缓存（价格更新/商品编辑时调用） */
    void evictProductCache(Long productId);
}
