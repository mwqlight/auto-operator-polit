package com.opolis.dto.request;

import com.opolis.entity.RaidGroup.RaidLevel;
import lombok.Data;
import lombok.Getter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;

/**
 * RAID操作请求DTO
 */
@Getter
@Data
public class RaidOperationRequest {

    /**
     * RAID组ID
     */
    private Long raidGroupId;

    /**
     * 操作类型
     */
    @NotNull(message = "操作类型不能为空")
    private RaidOperationType operationType;

    /**
     * 目标RAID级别（用于级别变更操作）
     */
    private RaidLevel targetRaidLevel;

    /**
     * 要添加的存储设备ID列表（用于扩展操作）
     */
    private List<Long> addDeviceIds;

    /**
     * 要移除的存储设备ID列表（用于缩减操作）
     */
    private List<Long> removeDeviceIds;

    /**
     * 要添加的热备盘ID列表（用于添加热备操作）
     */
    private List<Long> addHotSpareIds;

    /**
     * 要移除的热备盘ID列表（用于移除热备操作）
     */
    private List<Long> removeHotSpareIds;

    /**
     * 条带大小（用于创建或修改RAID）
     */
    @Min(value = 4, message = "条带大小不能小于4KB")
    private Integer stripeSize;

    /**
     * 块大小（用于创建或修改RAID）
     */
    @Min(value = 512, message = "块大小不能小于512B")
    private Integer blockSize;

    /**
     * 是否强制执行操作
     */
    private Boolean force;

    /**
     * 操作参数（用于特定操作的自定义参数）
     */
    private Map<String, Object> parameters;

    // 手动添加getter方法，确保编译器能够识别
    public Long getRaidGroupId() {
        return raidGroupId;
    }

    public RaidOperationType getOperationType() {
        return operationType;
    }

    public RaidLevel getTargetRaidLevel() {
        return targetRaidLevel;
    }

    public List<Long> getAddDeviceIds() {
        return addDeviceIds;
    }

    public List<Long> getRemoveDeviceIds() {
        return removeDeviceIds;
    }

    public List<Long> getAddHotSpareIds() {
        return addHotSpareIds;
    }

    public List<Long> getRemoveHotSpareIds() {
        return removeHotSpareIds;
    }

    public Integer getStripeSize() {
        return stripeSize;
    }

    public Integer getBlockSize() {
        return blockSize;
    }

    public Boolean getForce() {
        return force;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    /**
     * RAID操作类型枚举
     */
    public enum RaidOperationType {
        CREATE("创建RAID组"),
        DELETE("删除RAID组"),
        EXPAND("扩展RAID组"),
        SHRINK("缩减RAID组"),
        ADD_HOT_SPARE("添加热备盘"),
        REMOVE_HOT_SPARE("移除热备盘"),
        CHANGE_LEVEL("变更RAID级别"),
        REBUILD("重建RAID组"),
        VERIFY("校验RAID组"),
        REPAIR("修复RAID组"),
        SCRUB("擦除RAID组"),
        START("启动RAID组"),
        STOP("停止RAID组"),
        PAUSE("暂停RAID组"),
        RESUME("恢复RAID组"),
        OPTIMIZE("优化RAID组"),
        BALANCE("平衡RAID组"),
        MIGRATE("迁移RAID组"),
        SNAPSHOT("创建快照"),
        RESTORE("恢复快照"),
        BACKUP("备份RAID组"),
        RESTORE_FROM_BACKUP("从备份恢复"),
        SET_POLICY("设置策略"),
        GET_STATUS("获取状态"),
        GET_INFO("获取信息"),
        GET_PERFORMANCE("获取性能信息"),
        GET_HEALTH("获取健康状态"),
        GET_STATISTICS("获取统计信息");

        private final String description;

        RaidOperationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}