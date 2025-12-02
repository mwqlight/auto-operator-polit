package com.opolis.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import java.util.Map;

/**
 * 分区操作请求DTO
 */
@Data
public class PartitionOperationRequest {

    /**
     * 分区ID
     */
    private Long partitionId;

    /**
     * 操作类型
     */
    @NotNull(message = "操作类型不能为空")
    private PartitionOperationType operationType;

    /**
     * 新分区名称（用于重命名操作）
     */
    private String newName;

    /**
     * 新文件系统类型（用于格式化操作）
     */
    private String newFileSystem;

    /**
     * 新挂载点（用于挂载操作）
     */
    private String newMountPoint;

    /**
     * 新容量（GB，用于调整大小操作）
     */
    @Min(value = 1, message = "新容量必须大于0")
    private Long newCapacity;

    /**
     * 挂载选项（用于挂载操作）
     */
    private String mountOptions;

    /**
     * 新标签（用于设置标签操作）
     */
    private String newLabel;

    /**
     * 是否强制执行操作
     */
    private Boolean force;

    /**
     * 操作参数（用于特定操作的自定义参数）
     */
    private Map<String, Object> parameters;

    /**
     * 分区操作类型枚举
     */
    public enum PartitionOperationType {
        CREATE("创建分区"),
        DELETE("删除分区"),
        FORMAT("格式化分区"),
        MOUNT("挂载分区"),
        UNMOUNT("卸载分区"),
        RESIZE("调整分区大小"),
        RENAME("重命名分区"),
        MOVE("移动分区"),
        COPY("复制分区"),
        CLONE("克隆分区"),
        CHECK("检查分区"),
        REPAIR("修复分区"),
        DEFRAG("碎片整理"),
        SET_LABEL("设置标签"),
        SET_FLAGS("设置标志"),
        CHANGE_FS("更改文件系统"),
        BACKUP("备份分区"),
        RESTORE("恢复分区"),
        ENCRYPT("加密分区"),
        DECRYPT("解密分区"),
        SET_PERMISSIONS("设置权限"),
        SET_QUOTA("设置配额"),
        SET_MOUNT_OPTIONS("设置挂载选项"),
        GET_INFO("获取分区信息"),
        GET_USAGE("获取使用情况"),
        GET_STATUS("获取分区状态"),
        GET_HEALTH("获取健康状态"),
        GET_PERFORMANCE("获取性能信息");

        private final String description;

        PartitionOperationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}