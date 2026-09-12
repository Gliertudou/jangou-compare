package com.example.shop.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.shop.common.BusinessException;
import com.example.shop.dto.request.PlatformRequest;
import com.example.shop.entity.Platform;
import com.example.shop.entity.PlatformProduct;
import com.example.shop.mapper.PlatformMapper;
import com.example.shop.mapper.PlatformProductMapper;
import com.example.shop.service.PlatformService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * 平台服务实现
 */
@Service
@RequiredArgsConstructor
public class PlatformServiceImpl implements PlatformService {

    private static final Set<String> VALID_SOURCE_TYPES = Set.of("MOCK", "OPEN_API", "PUBLIC_PAGE");

    private final PlatformMapper platformMapper;
    private final PlatformProductMapper platformProductMapper;

    @Override
    public List<Platform> listEnabled() {
        return platformMapper.selectList(Wrappers.<Platform>lambdaQuery()
                .eq(Platform::getStatus, 1)
                .orderByAsc(Platform::getId));
    }

    @Override
    public List<Platform> adminList() {
        return platformMapper.selectList(Wrappers.<Platform>lambdaQuery()
                .orderByAsc(Platform::getId));
    }

    @Override
    public void adminCreate(PlatformRequest request) {
        validate(request);
        Long count = platformMapper.selectCount(
                Wrappers.<Platform>lambdaQuery().eq(Platform::getCode, request.getCode()));
        if (count > 0) {
            throw new BusinessException("平台编码已存在");
        }
        Platform platform = new Platform();
        applyRequest(platform, request);
        platformMapper.insert(platform);
    }

    @Override
    public void adminUpdate(Long id, PlatformRequest request) {
        Platform platform = requirePlatform(id);
        validate(request);
        applyRequest(platform, request);
        platformMapper.updateById(platform);
    }

    @Override
    public void adminDelete(Long id) {
        requirePlatform(id);
        Long count = platformProductMapper.selectCount(
                Wrappers.<PlatformProduct>lambdaQuery().eq(PlatformProduct::getPlatformId, id));
        if (count > 0) {
            throw new BusinessException("该平台下存在 " + count + " 条平台商品，无法删除");
        }
        platformMapper.deleteById(id);
    }

    private void validate(PlatformRequest request) {
        if (!VALID_SOURCE_TYPES.contains(request.getSourceType())) {
            throw new BusinessException("来源类型不合法，仅支持 MOCK / OPEN_API / PUBLIC_PAGE");
        }
    }

    private void applyRequest(Platform platform, PlatformRequest request) {
        platform.setName(request.getName());
        platform.setCode(request.getCode());
        platform.setLogo(request.getLogo());
        platform.setSourceType(request.getSourceType());
        platform.setBaseUrl(request.getBaseUrl());
        platform.setStatus(request.getStatus() == null ? 1 : request.getStatus());
    }

    private Platform requirePlatform(Long id) {
        Platform platform = platformMapper.selectById(id);
        if (platform == null) {
            throw new BusinessException(404, "平台不存在");
        }
        return platform;
    }
}
