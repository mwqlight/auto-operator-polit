package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 监控指标列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "监控指标列表响应")
public class MonitoringMetricListResponse {

    @Schema(description = "监控指标列表")
    private List<MonitoringMetricResponse> items;

    @Schema(description = "分页信息")
    private PageInfo pageInfo;

    @Schema(description = "统计信息")
    private MetricStatistics statistics;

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
    @Schema(description = "指标统计信息")
    public static class MetricStatistics {
        @Schema(description = "指标总数", example = "1000")
        private Long totalCount;

        @Schema(description = "指标类型分布", example = "{\"SYSTEM\": 500, \"APPLICATION\": 300, \"BUSINESS\": 200}")
        private Map<String, Long> typeDistribution;

        @Schema(description = "指标名称分布", example = "{\"cpu_usage\": 100, \"memory_usage\": 100, \"disk_usage\": 100}")
        private Map<String, Long> nameDistribution;

        @Schema(description = "服务器指标分布", example = "{\"server1\": 50, \"server2\": 50}")
        private Map<String, Long> serverDistribution;

        @Schema(description = "服务指标分布", example = "{\"nginx\": 30, \"mysql\": 30}")
        private Map<String, Long> serviceDistribution;
    }
}