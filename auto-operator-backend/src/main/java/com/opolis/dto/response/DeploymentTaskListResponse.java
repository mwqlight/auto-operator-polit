package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 部署任务列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "部署任务列表响应信息")
public class DeploymentTaskListResponse {

    @Schema(description = "部署任务列表")
    private List<DeploymentTaskResponse> items;

    @Schema(description = "分页信息")
    private PageInfo pageInfo;

    @Schema(description = "统计信息")
    private Statistics statistics;

    /**
     * 分页信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "分页信息")
    public static class PageInfo {

        @Schema(description = "当前页码")
        private Integer page;

        @Schema(description = "每页大小")
        private Integer size;

        @Schema(description = "总记录数")
        private Long total;

        @Schema(description = "总页数")
        private Integer totalPages;

        @Schema(description = "是否有上一页")
        private Boolean hasPrevious;

        @Schema(description = "是否有下一页")
        private Boolean hasNext;
    }

    /**
     * 统计信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "统计信息")
    public static class Statistics {

        @Schema(description = "任务总数")
        private Long totalCount;

        @Schema(description = "按状态统计")
        private Map<String, Long> statusDistribution;

        @Schema(description = "按类型统计")
        private Map<String, Long> typeDistribution;

        @Schema(description = "按优先级统计")
        private Map<String, Long> priorityDistribution;

        @Schema(description = "待执行任务数量")
        private Long pendingCount;

        @Schema(description = "已调度任务数量")
        private Long scheduledCount;

        @Schema(description = "执行中任务数量")
        private Long runningCount;

        @Schema(description = "成功任务数量")
        private Long successCount;

        @Schema(description = "失败任务数量")
        private Long failedCount;

        @Schema(description = "已取消任务数量")
        private Long cancelledCount;

        @Schema(description = "超时任务数量")
        private Long timeoutCount;

        @Schema(description = "回滚中任务数量")
        private Long rollingBackCount;

        @Schema(description = "回滚成功任务数量")
        private Long rollbackSuccessCount;

        @Schema(description = "回滚失败任务数量")
        private Long rollbackFailedCount;

        @Schema(description = "操作系统安装任务数量")
        private Long osInstallCount;

        @Schema(description = "操作系统更新任务数量")
        private Long osUpdateCount;

        @Schema(description = "操作系统配置任务数量")
        private Long osConfigureCount;

        @Schema(description = "服务安装任务数量")
        private Long serviceInstallCount;

        @Schema(description = "服务更新任务数量")
        private Long serviceUpdateCount;

        @Schema(description = "服务配置任务数量")
        private Long serviceConfigureCount;

        @Schema(description = "服务启动任务数量")
        private Long serviceStartCount;

        @Schema(description = "服务停止任务数量")
        private Long serviceStopCount;

        @Schema(description = "服务重启任务数量")
        private Long serviceRestartCount;

        @Schema(description = "服务卸载任务数量")
        private Long serviceUninstallCount;

        @Schema(description = "部署包任务数量")
        private Long deployPackageCount;

        @Schema(description = "回滚任务数量")
        private Long rollbackCount;

        @Schema(description = "自定义任务数量")
        private Long customCount;

        @Schema(description = "低优先级任务数量")
        private Long lowPriorityCount;

        @Schema(description = "普通优先级任务数量")
        private Long normalPriorityCount;

        @Schema(description = "高优先级任务数量")
        private Long highPriorityCount;

        @Schema(description = "紧急优先级任务数量")
        private Long urgentPriorityCount;

        @Schema(description = "今日任务数量")
        private Long todayCount;

        @Schema(description = "本周任务数量")
        private Long weekCount;

        @Schema(description = "本月任务数量")
        private Long monthCount;

        @Schema(description = "平均执行时长（秒）")
        private Double averageDuration;

        @Schema(description = "成功率（百分比）")
        private Double successRate;
    }
}