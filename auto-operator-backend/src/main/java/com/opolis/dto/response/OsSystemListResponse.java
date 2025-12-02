package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 操作系统列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作系统列表响应信息")
public class OsSystemListResponse {

    @Schema(description = "操作系统列表")
    private List<OsSystemResponse> items;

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

        @Schema(description = "操作系统总数")
        private Long totalCount;

        @Schema(description = "按状态统计")
        private Map<String, Long> statusDistribution;

        @Schema(description = "按类型统计")
        private Map<String, Long> typeDistribution;

        @Schema(description = "按架构统计")
        private Map<String, Long> architectureDistribution;

        @Schema(description = "运行中的操作系统数量")
        private Long runningCount;

        @Schema(description = "已停止的操作系统数量")
        private Long stoppedCount;

        @Schema(description = "错误的操作系统数量")
        private Long errorCount;

        @Schema(description = "Linux系统数量")
        private Long linuxCount;

        @Schema(description = "Windows系统数量")
        private Long windowsCount;

        @Schema(description = "Unix系统数量")
        private Long unixCount;

        @Schema(description = "macOS系统数量")
        private Long macosCount;

        @Schema(description = "其他系统数量")
        private Long otherCount;

        @Schema(description = "x86_64架构数量")
        private Long x86_64Count;

        @Schema(description = "ARM64架构数量")
        private Long arm64Count;

        @Schema(description = "其他架构数量")
        private Long otherArchitectureCount;
    }
}