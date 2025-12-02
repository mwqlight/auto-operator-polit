package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 预警规则列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "预警规则列表响应")
public class AlertRuleListResponse {

    @Schema(description = "预警规则列表")
    private List<AlertRuleResponse> items;

    @Schema(description = "分页信息")
    private PageInfo pageInfo;

    @Schema(description = "统计信息")
    private RuleStatistics statistics;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static AlertRuleListResponseBuilder builder() {
        return new AlertRuleListResponseBuilder();
    }
    
    public static class AlertRuleListResponseBuilder {
        private List<AlertRuleResponse> items;
        private PageInfo pageInfo;
        private RuleStatistics statistics;
        
        public AlertRuleListResponseBuilder items(List<AlertRuleResponse> items) {
            this.items = items;
            return this;
        }
        
        public AlertRuleListResponseBuilder pageInfo(PageInfo pageInfo) {
            this.pageInfo = pageInfo;
            return this;
        }
        
        public AlertRuleListResponseBuilder statistics(RuleStatistics statistics) {
            this.statistics = statistics;
            return this;
        }
        
        public AlertRuleListResponse build() {
            AlertRuleListResponse response = new AlertRuleListResponse();
            response.items = this.items;
            response.pageInfo = this.pageInfo;
            response.statistics = this.statistics;
            return response;
        }
    }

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
        
        // 手动添加 builder 方法，解决 Lombok 注解处理器问题
        public static PageInfoBuilder builder() {
            return new PageInfoBuilder();
        }
        
        public static class PageInfoBuilder {
            private Integer page;
            private Integer size;
            private Long total;
            private Integer totalPages;
            
            public PageInfoBuilder page(Integer page) {
                this.page = page;
                return this;
            }
            
            public PageInfoBuilder size(Integer size) {
                this.size = size;
                return this;
            }
            
            public PageInfoBuilder total(Long total) {
                this.total = total;
                return this;
            }
            
            public PageInfoBuilder totalPages(Integer totalPages) {
                this.totalPages = totalPages;
                return this;
            }
            
            public PageInfo build() {
                PageInfo pageInfo = new PageInfo();
                pageInfo.page = this.page;
                pageInfo.size = this.size;
                pageInfo.total = this.total;
                pageInfo.totalPages = this.totalPages;
                return pageInfo;
            }
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "规则统计信息")
    public static class RuleStatistics {
        @Schema(description = "规则总数", example = "50")
        private Long totalCount;

        @Schema(description = "状态分布", example = "{\"ENABLED\": 40, \"DISABLED\": 10}")
        private Map<String, Long> statusDistribution;

        @Schema(description = "严重级别分布", example = "{\"CRITICAL\": 10, \"WARNING\": 20, \"INFO\": 20}")
        private Map<String, Long> severityDistribution;

        @Schema(description = "指标分布", example = "{\"cpu_usage\": 10, \"memory_usage\": 10, \"disk_usage\": 10}")
        private Map<String, Long> metricDistribution;

        @Schema(description = "服务器规则分布", example = "{\"server1\": 15, \"server2\": 15}")
        private Map<String, Long> serverDistribution;

        @Schema(description = "服务规则分布", example = "{\"nginx\": 10, \"mysql\": 10}")
        private Map<String, Long> serviceDistribution;

        @Schema(description = "今日触发次数", example = "25")
        private Long todayTriggerCount;

        @Schema(description = "本周触发次数", example = "100")
        private Long weekTriggerCount;
    }
}