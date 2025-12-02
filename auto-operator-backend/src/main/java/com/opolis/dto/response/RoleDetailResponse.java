package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色详情响应DTO
 * 
 * @author Auto Operator Team
 */
@Data
@Builder
@Schema(description = "角色详情响应")
public class RoleDetailResponse {
    
    @Schema(description = "角色ID")
    private Long id;
    
    @Schema(description = "角色名称")
    private String name;
    
    @Schema(description = "角色编码")
    private String code;
    
    @Schema(description = "角色描述")
    private String description;
    
    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;
    
    @Schema(description = "权限编码列表")
    private List<String> permissionCodes;
    
    @Schema(description = "使用该角色的用户数量")
    private Integer userCount;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}