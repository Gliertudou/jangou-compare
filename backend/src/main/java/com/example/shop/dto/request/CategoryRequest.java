package com.example.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 后台-分类新增/编辑请求
 */
@Data
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    private String name;

    private String icon;

    private Integer sort;

    private Integer status;
}
