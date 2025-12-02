package com.opolis.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 监控仪表板列表响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "监控仪表板列表响应")
public class MonitoringDashboardListResponse {

    @Schema(description = "监控仪表板列表")
    private List<MonitoringDashboardResponse> items;

    @Schema(description = "分页信息")
    private PageInfo pageInfo;

    @Schema(description = "统计信息")
    private DashboardStatistics statistics;
    
    // 手动添加 builder 方法，解决 Lombok 注解处理器问题
    public static MonitoringDashboardListResponseBuilder builder() {
        return new MonitoringDashboardListResponseBuilder();
    }
    
    public static class MonitoringDashboardListResponseBuilder {
        private List<MonitoringDashboardResponse> items;
        private PageInfo pageInfo;
        private DashboardStatistics statistics;
        
        public MonitoringDashboardListResponseBuilder items(List<MonitoringDashboardResponse> items) {
            this.items = items;
            return this;
        }
        
        public MonitoringDashboardListResponseBuilder pageInfo(PageInfo pageInfo) {
            this.pageInfo = pageInfo;
            return this;
        }
        
        public MonitoringDashboardListResponseBuilder statistics(DashboardStatistics statistics) {
            this.statistics = statistics;
            return this;
        }
        
        public MonitoringDashboardListResponse build() {
            MonitoringDashboardListResponse response = new MonitoringDashboardListResponse();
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
        
        // 手动添加 builder 方法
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
    @Schema(description = "仪表板统计信息")
    public static class DashboardStatistics {
        @Schema(description = "仪表板总数", example = "50")
        private Long totalCount;

        @Schema(description = "公开仪表板数量", example = "30")
        private Integer publicCount;

        @Schema(description = "私有仪表板数量", example = "20")
        private Integer privateCount;

        @Schema(description = "收藏仪表板数量", example = "15")
        private Integer favoriteCount;

        @Schema(description = "类型分布", example = "{\"SYSTEM\": 20, \"APPLICATION\": 15, \"BUSINESS\": 15}")
        private Map<String, Long> typeDistribution;

        @Schema(description = "可见性分布", example = "{\"true\": 30, \"false\": 20}")
        private Map<String, Long> visibilityDistribution;

        @Schema(description = "创建者分布", example = "{\"admin\": 25, \"user1\": 15, \"user2\": 10}")
        private Map<String, Long> creatorDistribution;

        @Schema(description = "标签分布", example = "{\"系统\": 15, \"监控\": 15, \"业务\": 10}")
        private Map<String, Long> tagDistribution;

        @Schema(description = "今日查看次数", example = "500")
        private Long todayViewCount;

        @Schema(description = "本周查看次数", example = "2000")
        private Long weekViewCount;

        @Schema(description = "平均查看次数", example = "40")
        private Double avgViewCount;

        @Schema(description = "最热门仪表板", example = "[{\"name\": \"系统总览\", \"viewCount\": 100}]")
        private List<Map<String, Object>> popularDashboards;
        
        // 手动添加 builder 方法
        public static DashboardStatisticsBuilder builder() {
            return new DashboardStatisticsBuilder();
        }
        
        // 添加 toBuilder 方法
        public DashboardStatisticsBuilder toBuilder() {
            return new DashboardStatisticsBuilder()
                .totalCount(this.totalCount)
                .publicCount(this.publicCount)
                .privateCount(this.privateCount)
                .favoriteCount(this.favoriteCount)
                .typeDistribution(this.typeDistribution)
                .visibilityDistribution(this.visibilityDistribution)
                .creatorDistribution(this.creatorDistribution)
                .tagDistribution(this.tagDistribution)
                .todayViewCount(this.todayViewCount)
                .weekViewCount(this.weekViewCount)
                .avgViewCount(this.avgViewCount)
                .popularDashboards(this.popularDashboards);
        }
        
        public static class DashboardStatisticsBuilder {
            private Long totalCount;
            private Integer publicCount;
            private Integer privateCount;
            private Integer favoriteCount;
            private Map<String, Long> typeDistribution;
            private Map<String, Long> visibilityDistribution;
            private Map<String, Long> creatorDistribution;
            private Map<String, Long> tagDistribution;
            private Long todayViewCount;
            private Long weekViewCount;
            private Double avgViewCount;
            private List<Map<String, Object>> popularDashboards;
            
            public DashboardStatisticsBuilder totalCount(Long totalCount) {
                this.totalCount = totalCount;
                return this;
            }
            
            public DashboardStatisticsBuilder publicCount(Integer publicCount) {
                this.publicCount = publicCount;
                return this;
            }
            
            public DashboardStatisticsBuilder privateCount(Integer privateCount) {
                this.privateCount = privateCount;
                return this;
            }
            
            public DashboardStatisticsBuilder favoriteCount(Integer favoriteCount) {
                this.favoriteCount = favoriteCount;
                return this;
            }
            
            public DashboardStatisticsBuilder typeDistribution(Map<String, Long> typeDistribution) {
                this.typeDistribution = typeDistribution;
                return this;
            }
            
            public DashboardStatisticsBuilder visibilityDistribution(Map<String, Long> visibilityDistribution) {
                this.visibilityDistribution = visibilityDistribution;
                return this;
            }
            
            public DashboardStatisticsBuilder creatorDistribution(Map<String, Long> creatorDistribution) {
                this.creatorDistribution = creatorDistribution;
                return this;
            }
            
            public DashboardStatisticsBuilder tagDistribution(Map<String, Long> tagDistribution) {
                this.tagDistribution = tagDistribution;
                return this;
            }
            
            public DashboardStatisticsBuilder todayViewCount(Long todayViewCount) {
                this.todayViewCount = todayViewCount;
                return this;
            }
            
            public DashboardStatisticsBuilder weekViewCount(Long weekViewCount) {
                this.weekViewCount = weekViewCount;
                return this;
            }
            
            public DashboardStatisticsBuilder avgViewCount(Double avgViewCount) {
                this.avgViewCount = avgViewCount;
                return this;
            }
            
            public DashboardStatisticsBuilder popularDashboards(List<Map<String, Object>> popularDashboards) {
                this.popularDashboards = popularDashboards;
                return this;
            }
            
            public DashboardStatistics build() {
                DashboardStatistics statistics = new DashboardStatistics();
                statistics.totalCount = this.totalCount;
                statistics.publicCount = this.publicCount;
                statistics.privateCount = this.privateCount;
                statistics.favoriteCount = this.favoriteCount;
                statistics.typeDistribution = this.typeDistribution;
                statistics.visibilityDistribution = this.visibilityDistribution;
                statistics.creatorDistribution = this.creatorDistribution;
                statistics.tagDistribution = this.tagDistribution;
                statistics.todayViewCount = this.todayViewCount;
                statistics.weekViewCount = this.weekViewCount;
                statistics.avgViewCount = this.avgViewCount;
                statistics.popularDashboards = this.popularDashboards;
                return statistics;
            }
        }
    }
}