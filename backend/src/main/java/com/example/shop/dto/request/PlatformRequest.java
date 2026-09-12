package com.example.shop.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 后台-平台新增/编辑请求
 */
@Data
public class PlatformRequest {

    @NotBlank(message = "平台名称不能为空")
    private String name;

    @NotBlank(message = "平台编码不能为空")
    private String code;

    private String logo;

    @NotBlank(message = "来源类型不能为空")
    private String sourceType;

    private String baseUrl;

    private Integer status;
}
