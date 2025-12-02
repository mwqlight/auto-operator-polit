package com.opolis.dto.response;

import com.opolis.entity.DeploymentTask;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 部署任务响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "部署任务响应信息")
public class DeploymentTaskResponse {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "任务名称")
    private String name;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "任务类型")
    private DeploymentTask.TaskType taskType;

    @Schema(description = "任务状态")
    private DeploymentTask.TaskStatus status;

    @Schema(description = "目标服务器ID")
    private Long serverId;

    @Schema(description = "目标服务器名称")
    private String serverName;

    @Schema(description = "目标操作系统ID")
    private Long osId;

    @Schema(description = "目标操作系统名称")
    private String osName;

    @Schema(description = "目标服务ID")
    private Long serviceId;

    @Schema(description = "目标服务名称")
    private String serviceName;

    @Schema(description = "部署包路径")
    private String packagePath;

    @Schema(description = "部署包大小（MB）")
    private Long packageSize;

    @Schema(description = "部署包校验和")
    private String packageChecksum;

    @Schema(description = "部署脚本路径")
    private String scriptPath;

    @Schema(description = "部署配置")
    private String configuration;

    @Schema(description = "部署参数")
    private String parameters;

    @Schema(description = "环境变量")
    private String environmentVariables;

    @Schema(description = "创建人ID")
    private Long creatorId;

    @Schema(description = "创建人姓名")
    private String creatorName;

    @Schema(description = "执行人ID")
    private Long executorId;

    @Schema(description = "执行人姓名")
    private String executorName;

    @Schema(description = "计划执行时间")
    private LocalDateTime scheduledTime;

    @Schema(description = "实际开始时间")
    private LocalDateTime startTime;

    @Schema(description = "实际结束时间")
    private LocalDateTime endTime;

    @Schema(description = "执行时长（秒）")
    private Long duration;

    @Schema(description = "进度百分比")
    private Integer progress;

    @Schema(description = "当前步骤")
    private String currentStep;

    @Schema(description = "总步骤数")
    private Integer totalSteps;

    @Schema(description = "成功步骤数")
    private Integer successSteps;

    @Schema(description = "失败步骤数")
    private Integer failedSteps;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "错误堆栈")
    private String errorStack;

    @Schema(description = "回滚策略")
    private String rollbackStrategy;

    @Schema(description = "是否启用回滚")
    private Boolean rollbackEnabled;

    @Schema(description = "回滚任务ID")
    private Long rollbackTaskId;

    @Schema(description = "是否启用通知")
    private Boolean notificationEnabled;

    @Schema(description = "通知方式")
    private String notificationMethods;

    @Schema(description = "通知接收人")
    private String notificationRecipients;

    @Schema(description = "任务标签")
    private String tags;

    @Schema(description = "任务优先级")
    private DeploymentTask.Priority priority;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "更新人")
    private String updater;
}