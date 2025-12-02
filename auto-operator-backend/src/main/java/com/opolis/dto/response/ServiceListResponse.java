package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 服务列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "服务列表响应信息")
public class ServiceListResponse {

    @Schema(description = "服务列表")
    private List<ServiceResponse> items;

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

        @Schema(description = "服务总数")
        private Long totalCount;

        @Schema(description = "按状态统计")
        private Map<String, Long> statusDistribution;

        @Schema(description = "按类型统计")
        private Map<String, Long> typeDistribution;

        @Schema(description = "按健康状态统计")
        private Map<String, Long> healthStatusDistribution;

        @Schema(description = "运行中的服务数量")
        private Long runningCount;

        @Schema(description = "已停止的服务数量")
        private Long stoppedCount;

        @Schema(description = "错误的服务数量")
        private Long errorCount;

        @Schema(description = "数据库服务数量")
        private Long databaseCount;

        @Schema(description = "Web服务器数量")
        private Long webServerCount;

        @Schema(description = "应用服务器数量")
        private Long applicationCount;

        @Schema(description = "缓存服务数量")
        private Long cacheCount;

        @Schema(description = "消息队列数量")
        private Long messageQueueCount;

        @Schema(description = "搜索引擎数量")
        private Long searchEngineCount;

        @Schema(description = "监控服务数量")
        private Long monitoringCount;

        @Schema(description = "日志服务数量")
        private Long loggingCount;

        @Schema(description = "安全服务数量")
        private Long securityCount;

        @Schema(description = "网络服务数量")
        private Long networkCount;

        @Schema(description = "存储服务数量")
        private Long storageCount;

        @Schema(description = "系统服务数量")
        private Long systemCount;

        @Schema(description = "自定义服务数量")
        private Long customCount;

        @Schema(description = "健康的服务数量")
        private Long healthyCount;

        @Schema(description = "警告的服务数量")
        private Long warningCount;

        @Schema(description = "严重的服务数量")
        private Long criticalCount;

        @Schema(description = "健康状态未知的服务数量")
        private Long unknownCount;

        @Schema(description = "启用监控的服务数量")
        private Long monitoringEnabledCount;

        @Schema(description = "启用备份的服务数量")
        private Long backupEnabledCount;

        @Schema(description = "开机自启的服务数量")
        private Long autoStartCount;
    }
}