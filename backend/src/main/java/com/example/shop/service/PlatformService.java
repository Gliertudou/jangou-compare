package com.example.shop.service;

import com.example.shop.dto.request.PlatformRequest;
import com.example.shop.entity.Platform;

import java.util.List;

/**
 * 平台服务
 */
public interface PlatformService {

    /** 全部启用平台 */
    List<Platform> listEnabled();

    /** 后台：全量平台 */
    List<Platform> adminList();

    void adminCreate(PlatformRequest request);

    void adminUpdate(Long id, PlatformRequest request);

    void adminDelete(Long id);
}
