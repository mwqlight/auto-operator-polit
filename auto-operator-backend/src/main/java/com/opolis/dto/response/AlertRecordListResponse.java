package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 预警记录列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "预警记录列表响应")
public class AlertRecordListResponse {

    @Schema(description = "预警记录列表")
    private List<AlertRecordResponse> items;

    @Schema(description = "分页信息")
    private PageInfo pageInfo;

    @Schema(description = "统计信息")
    private RecordStatistics statistics;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "分页信息")
    public static class PageInfo {
        @Schema(description = "当前页码", example = "1")
        private Integer page;

        @Schema(description = "每页大小", example = "20")
        private Integer size;

        @Schema(description = "总记录数", example = "100")
        private Long total;

        @Schema(description = "总页数", example = "5")
        private Integer totalPages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "记录统计信息")
    public static class RecordStatistics {
        @Schema(description = "记录总数", example = "500")
        private Long totalCount;

        @Schema(description = "状态分布", example = "{\"OPEN\": 50, \"RESOLVED\": 400, \"SUPPRESSED\": 50}")
        private Map<String, Long> statusDistribution;

        @Schema(description = "严重级别分布", example = "{\"CRITICAL\": 100, \"WARNING\": 300, \"INFO\": 100}")
        private Map<String, Long> severityDistribution;

        @Schema(description = "指标分布", example = "{\"cpu_usage\": 100, \"memory_usage\": 100, \"disk_usage\": 100}")
        private Map<String, Long> metricDistribution;

        @Schema(description = "服务器记录分布", example = "{\"server1\": 150, \"server2\": 150}")
        private Map<String, Long> serverDistribution;

        @Schema(description = "服务记录分布", example = "{\"nginx\": 100, \"mysql\": 100}")
        private Map<String, Long> serviceDistribution;

        @Schema(description = "今日新增记录数", example = "25")
        private Long todayNewCount;

        @Schema(description = "今日解决记录数", example = "20")
        private Long todayResolvedCount;

        @Schema(description = "平均解决时间(分钟)", example = "30")
        private Double avgResolveTimeMinutes;

        @Schema(description = "解决率", example = "0.8")
        private Double resolutionRate;
    }
}