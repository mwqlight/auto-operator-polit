package com.opolis.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opolis.dto.response.MonitoringDashboardListResponse;
import com.opolis.dto.response.MonitoringDashboardResponse;
import com.opolis.entity.MonitoringDashboard;
import com.opolis.repository.MonitoringDashboardRepository;
import com.opolis.service.MonitoringDashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 监控仪表板服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonitoringDashboardServiceImpl implements MonitoringDashboardService {

    private static final Logger log = LoggerFactory.getLogger(MonitoringDashboardServiceImpl.class);
    
    private final MonitoringDashboardRepository monitoringDashboardRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public MonitoringDashboardResponse createDashboard(String name, String description, String type,
                                                       boolean isPublic, String config, String filter,
                                                       List<String> tags, int refreshInterval, String creator) {
        // 检查仪表板名称是否已存在
        if (monitoringDashboardRepository.existsByName(name)) {
            throw new RuntimeException("Dashboard name already exists: " + name);
        }
        
        MonitoringDashboard dashboard = MonitoringDashboard.builder()
                .name(name)
                .description(description)
                .type(MonitoringDashboard.DashboardType.valueOf(type))
                .isPublic(isPublic)
                .config(config)
                .filter(filter)
                .tags(tags)
                .refreshInterval(refreshInterval)
                .creator(creator)
                .viewCount(0)
                .isFavorite(false)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        MonitoringDashboard savedDashboard = monitoringDashboardRepository.save(dashboard);
        log.info("Created monitoring dashboard: {}", savedDashboard.getId());
        
        return convertToResponse(savedDashboard);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public MonitoringDashboardResponse updateDashboard(Long id, String name, String description, String type,
                                                       boolean isPublic, String config, String filter,
                                                       List<String> tags, int refreshInterval) {
        MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        // 检查仪表板名称是否已存在（排除当前仪表板）
        if (!dashboard.getName().equals(name) && monitoringDashboardRepository.existsByName(name)) {
            throw new RuntimeException("Dashboard name already exists: " + name);
        }
        
        dashboard.setName(name);
        dashboard.setDescription(description);
        dashboard.setType(MonitoringDashboard.DashboardType.valueOf(type));
        dashboard.setIsPublic(isPublic);
        dashboard.setConfig(config);
        dashboard.setFilter(filter);
        dashboard.setTags(tags);
        dashboard.setRefreshInterval(refreshInterval);
        dashboard.setUpdateTime(LocalDateTime.now());
        
        MonitoringDashboard savedDashboard = monitoringDashboardRepository.save(dashboard);
        log.info("Updated monitoring dashboard: {}", savedDashboard.getId());
        
        return convertToResponse(savedDashboard);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public void deleteDashboard(Long id) {
        if (!monitoringDashboardRepository.existsById(id)) {
            throw new RuntimeException("Dashboard not found with id: " + id);
        }
        monitoringDashboardRepository.deleteById(id);
        log.info("Deleted monitoring dashboard: {}", id);
    }

    @Override
    @Cacheable(value = "dashboards", key = "#id")
    public MonitoringDashboardResponse getDashboardById(Long id) {
        MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        // 增加查看次数
        incrementViewCount(id);
        
        return convertToResponse(dashboard);
    }

    @Override
    public MonitoringDashboardResponse getDashboardByName(String name) {
        MonitoringDashboard dashboard = monitoringDashboardRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with name: " + name));
        
        // 增加查看次数
        incrementViewCount(dashboard.getId());
        
        return convertToResponse(dashboard);
    }

    @Override
    public MonitoringDashboardListResponse getDashboardsByPage(int page, int size, String name, String type,
                                                               Boolean isPublic, String creator, String tag) {
        Sort sort = Sort.by(Sort.Direction.DESC, "updateTime");
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        
        Page<MonitoringDashboard> dashboardPage;
        if (name != null && type != null && isPublic != null && creator != null && tag != null) {
            dashboardPage = monitoringDashboardRepository.findByNameContainingAndTypeAndIsPublicAndCreatorAndTagsContaining(
                    name, type.toString(), isPublic, creator, tag, pageable);
        } else if (name != null && type != null && isPublic != null) {
            dashboardPage = monitoringDashboardRepository.findByNameContainingAndTypeAndIsPublic(name, type.toString(), isPublic, pageable);
        } else if (name != null && type != null) {
            dashboardPage = monitoringDashboardRepository.findByNameContainingAndType(name, type.toString(), pageable);
        } else if (name != null) {
            dashboardPage = monitoringDashboardRepository.findByNameContaining(name, pageable);
        } else if (type != null) {
            dashboardPage = monitoringDashboardRepository.findByType(type.toString(), pageable);
        } else if (isPublic != null) {
            dashboardPage = monitoringDashboardRepository.findByIsPublic(isPublic, pageable);
        } else if (creator != null) {
            dashboardPage = monitoringDashboardRepository.findByCreator(creator, pageable);
        } else if (tag != null) {
            dashboardPage = monitoringDashboardRepository.findByTagsContaining(tag, pageable);
        } else {
            dashboardPage = monitoringDashboardRepository.findAll(pageable);
        }
        
        List<MonitoringDashboardResponse> dashboardResponses = dashboardPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        Map<String, Object> statisticsMap = getDashboardStatistics();
        
        // 转换为DashboardStatistics类型
        MonitoringDashboardListResponse.DashboardStatistics statistics = 
            MonitoringDashboardListResponse.DashboardStatistics.builder()
                .totalCount(((Integer) statisticsMap.get("totalCount")).longValue())
                .publicCount(0) // 需要从visibilityDistribution中计算
                .privateCount(0) // 需要从visibilityDistribution中计算
                .favoriteCount(0) // 需要从favoriteDistribution中计算
                .avgViewCount(((Number) statisticsMap.get("avgViewCount")).doubleValue())
                .build();
        
        // 从visibilityDistribution中计算publicCount和privateCount
        List<Map<String, Object>> visibilityDistribution = 
            (List<Map<String, Object>>) statisticsMap.get("visibilityDistribution");
        if (visibilityDistribution != null) {
            for (Map<String, Object> item : visibilityDistribution) {
                if ("true".equals(String.valueOf(item.get("isPublic")))) {
                    statistics = statistics.toBuilder()
                        .publicCount(((Number) item.get("count")).intValue())
                        .build();
                } else {
                    statistics = statistics.toBuilder()
                        .privateCount(((Number) item.get("count")).intValue())
                        .build();
                }
            }
        }
        
        return MonitoringDashboardListResponse.builder()
                .items(dashboardResponses)
                .pageInfo(MonitoringDashboardListResponse.PageInfo.builder()
                        .page(page)
                        .size(size)
                        .total(dashboardPage.getTotalElements())
                        .totalPages(dashboardPage.getTotalPages())
                        .build())
                .statistics(statistics)
                .build();
    }

    @Override
    public List<MonitoringDashboardResponse> getDashboardsByType(String type) {
        List<MonitoringDashboard> dashboards = monitoringDashboardRepository.findByType(type);
        return dashboards.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringDashboardResponse> getPublicDashboards() {
        List<MonitoringDashboard> dashboards = monitoringDashboardRepository.findByIsPublic(true);
        return dashboards.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringDashboardResponse> getDashboardsByCreator(String creator) {
        List<MonitoringDashboard> dashboards = monitoringDashboardRepository.findByCreator(creator);
        return dashboards.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringDashboardResponse> getDashboardsByTag(String tag) {
        List<MonitoringDashboard> dashboards = monitoringDashboardRepository.findByTagsContaining(tag);
        return dashboards.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringDashboardResponse> getPopularDashboards(int limit) {
        Sort sort = Sort.by(Sort.Direction.DESC, "viewCount");
        Pageable pageable = PageRequest.of(0, limit, sort);
        Page<MonitoringDashboard> dashboardPage = monitoringDashboardRepository.findAll(pageable);
        
        return dashboardPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringDashboardResponse> getRecentDashboards(int limit) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        Pageable pageable = PageRequest.of(0, limit, sort);
        Page<MonitoringDashboard> dashboardPage = monitoringDashboardRepository.findAll(pageable);
        
        return dashboardPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public void incrementViewCount(Long id) {
        monitoringDashboardRepository.incrementViewCount(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public void favoriteDashboard(Long id, String username) {
        // 这里简化处理，实际应用中可能需要关联表来管理用户收藏关系
        MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        dashboard.setIsFavorite(true);
        monitoringDashboardRepository.save(dashboard);
        
        log.info("User {} favorited dashboard: {}", username, id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public void unfavoriteDashboard(Long id, String username) {
        MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        dashboard.setIsFavorite(false);
        monitoringDashboardRepository.save(dashboard);
        
        log.info("User {} unfavorited dashboard: {}", username, id);
    }

    @Override
    public boolean isFavoriteDashboard(Long id, String username) {
        MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        return dashboard.getIsFavorite();
    }

    @Override
    public List<MonitoringDashboardResponse> getFavoriteDashboards(String username) {
        List<MonitoringDashboard> dashboards = monitoringDashboardRepository.findByIsFavorite(true);
        return dashboards.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public MonitoringDashboardResponse copyDashboard(Long id, String newName, String creator) {
        MonitoringDashboard originalDashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        // 检查新仪表板名称是否已存在
        if (monitoringDashboardRepository.existsByName(newName)) {
            throw new RuntimeException("Dashboard name already exists: " + newName);
        }
        
        MonitoringDashboard newDashboard = MonitoringDashboard.builder()
                .name(newName)
                .description("Copy of: " + originalDashboard.getDescription())
                .type(originalDashboard.getType())
                .isPublic(false)  // 复制的仪表板默认私有
                .config(originalDashboard.getConfig())
                .filter(originalDashboard.getFilter())
                .tags(originalDashboard.getTags())
                .refreshInterval(originalDashboard.getRefreshInterval())
                .creator(creator)
                .viewCount(0)
                .isFavorite(false)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        MonitoringDashboard savedDashboard = monitoringDashboardRepository.save(newDashboard);
        log.info("Copied dashboard: {} -> {}", id, savedDashboard.getId());
        
        return convertToResponse(savedDashboard);
    }

    @Override
    public String exportDashboard(Long id) {
        MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
        
        // 转换为JSON格式
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"name\":\"").append(dashboard.getName()).append("\",");
        sb.append("\"description\":\"").append(dashboard.getDescription()).append("\",");
        sb.append("\"type\":\"").append(dashboard.getType()).append("\",");
        sb.append("\"isPublic\":").append(dashboard.getIsPublic()).append(",");
        sb.append("\"config\":\"").append(dashboard.getConfig()).append("\",");
        sb.append("\"filter\":\"").append(dashboard.getFilter()).append("\",");
        sb.append("\"tags\":").append(dashboard.getTags()).append(",");
        sb.append("\"refreshInterval\":").append(dashboard.getRefreshInterval());
        sb.append("}");
        
        return sb.toString();
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public MonitoringDashboardResponse importDashboard(String data, String creator) {
        // 实现导入逻辑，这里简化处理
        // 实际应用中应该解析JSON数据并创建仪表板
        return null;
    }

    @Override
    @Cacheable(value = "dashboardStatistics")
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        long totalCount = monitoringDashboardRepository.count();
        statistics.put("totalCount", totalCount);
        
        // 类型分布
        List<Object[]> typeDistributionObjs = monitoringDashboardRepository.getTypeDistribution();
        List<Map<String, Object>> typeDistribution = typeDistributionObjs.stream()
                .map(obj -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("type", obj[0]);
                    map.put("count", obj[1]);
                    return map;
                })
                .collect(Collectors.toList());
        statistics.put("typeDistribution", typeDistribution);
        
        // 可见性分布
        List<Object[]> visibilityDistributionObjs = monitoringDashboardRepository.getVisibilityDistribution();
        List<Map<String, Object>> visibilityDistribution = visibilityDistributionObjs.stream()
                .map(obj -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("isPublic", obj[0]);
                    map.put("count", obj[1]);
                    return map;
                })
                .collect(Collectors.toList());
        statistics.put("visibilityDistribution", visibilityDistribution);
        
        // 创建者分布
        List<Object[]> creatorDistributionObjs = monitoringDashboardRepository.getCreatorDistribution();
        List<Map<String, Object>> creatorDistribution = creatorDistributionObjs.stream()
                .map(obj -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("creator", obj[0]);
                    map.put("count", obj[1]);
                    return map;
                })
                .collect(Collectors.toList());
        statistics.put("creatorDistribution", creatorDistribution);
        
        // 标签分布
        List<Object[]> tagDistributionObjs = monitoringDashboardRepository.getTagDistribution();
        List<Map<String, Object>> tagDistribution = tagDistributionObjs.stream()
                .map(obj -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("tag", obj[0]);
                    map.put("count", obj[1]);
                    return map;
                })
                .collect(Collectors.toList());
        statistics.put("tagDistribution", tagDistribution);
        
        // 今日查看次数
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long todayViewCount = monitoringDashboardRepository.getViewCountByTimeRange(todayStart, todayEnd);
        statistics.put("todayViewCount", todayViewCount);
        
        // 本周查看次数
        LocalDateTime weekStart = todayStart.minusDays(todayStart.getDayOfWeek().getValue() - 1);
        LocalDateTime weekEnd = weekStart.plusDays(7);
        long weekViewCount = monitoringDashboardRepository.getViewCountByTimeRange(weekStart, weekEnd);
        statistics.put("weekViewCount", weekViewCount);
        
        // 平均查看次数
        double avgViewCount = monitoringDashboardRepository.getAverageViewCount();
        statistics.put("avgViewCount", avgViewCount);
        
        // 最热门仪表板
        List<MonitoringDashboard> popularDashboards = monitoringDashboardRepository.findTop10ByOrderByViewCountDesc();
        statistics.put("popularDashboards", popularDashboards.stream()
                .map(dashboard -> Map.of(
                        "id", dashboard.getId(),
                        "name", dashboard.getName(),
                        "viewCount", dashboard.getViewCount()
                ))
                .collect(Collectors.toList()));
        
        return statistics;
    }

    @Override
    public Map<String, Object> getDashboardTypeStatistics() {
        List<Object[]> typeStats = monitoringDashboardRepository.getTypeStatistics();
        return Map.of("typeStatistics", typeStats.stream()
                .map(obj -> Map.of(
                        "type", obj[0],
                        "count", obj[1]
                ))
                .collect(Collectors.toList()));
    }

    @Override
    public Map<String, Object> getDashboardCreatorStatistics() {
        List<Object[]> creatorStats = monitoringDashboardRepository.getCreatorStatistics();
        return Map.of("creatorStatistics", creatorStats.stream()
                .map(obj -> Map.of(
                        "creator", obj[0],
                        "count", obj[1]
                ))
                .collect(Collectors.toList()));
    }

    @Override
    public Map<String, Object> getDashboardTagStatistics() {
        List<Object[]> tagStats = monitoringDashboardRepository.getTagDistribution();
        return Map.of("tagStatistics", tagStats.stream()
                .map(obj -> Map.of(
                        "tag", obj[0],
                        "count", obj[1]
                ))
                .collect(Collectors.toList()));
    }

    @Override
    public Map<String, Object> getDashboardViewStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        List<Object[]> viewStats = monitoringDashboardRepository.getViewStatistics(startTime, endTime);
        return Map.of("viewStatistics", viewStats.stream()
                .map(obj -> Map.of(
                        "id", obj[0],
                        "name", obj[1],
                        "viewCount", obj[2]
                ))
                .collect(Collectors.toList()));
    }

    @Override
    public Map<String, Object> getDashboardFavoriteStatistics() {
        List<Object[]> favoriteStats = monitoringDashboardRepository.getFavoriteStatistics();
        return Map.of("favoriteStatistics", favoriteStats.stream()
                .map(obj -> Map.of(
                        "isFavorite", obj[0],
                        "count", obj[1]
                ))
                .collect(Collectors.toList()));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public Map<String, Object> batchDeleteDashboards(List<Long> ids) {
        int successCount = 0;
        List<String> failedIds = new ArrayList<>();
        
        for (Long id : ids) {
            try {
                deleteDashboard(id);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to delete dashboard: {}", id, e);
                failedIds.add(id.toString());
            }
        }
        
        return Map.of(
                "totalCount", ids.size(),
                "successCount", successCount,
                "failedCount", ids.size() - successCount,
                "failedIds", failedIds
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dashboards", "dashboardStatistics"}, allEntries = true)
    public Map<String, Object> batchUpdateDashboardVisibility(List<Long> ids, boolean isPublic) {
        int successCount = 0;
        List<String> failedIds = new ArrayList<>();
        
        for (Long id : ids) {
            try {
                MonitoringDashboard dashboard = monitoringDashboardRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Dashboard not found with id: " + id));
                
                dashboard.setIsPublic(isPublic);
                dashboard.setUpdateTime(LocalDateTime.now());
                monitoringDashboardRepository.save(dashboard);
                
                successCount++;
            } catch (Exception e) {
                log.error("Failed to update dashboard visibility: {}", id, e);
                failedIds.add(id.toString());
            }
        }
        
        return Map.of(
                "totalCount", ids.size(),
                "successCount", successCount,
                "failedCount", ids.size() - successCount,
                "failedIds", failedIds
        );
    }

    @Override
    public List<MonitoringDashboardResponse> searchDashboards(String keyword, int limit) {
        Sort sort = Sort.by(Sort.Direction.DESC, "viewCount");
        Pageable pageable = PageRequest.of(0, limit, sort);
        Page<MonitoringDashboard> dashboardPage = monitoringDashboardRepository.findByNameContainingOrDescriptionContaining(
                keyword, keyword, pageable);
        
        return dashboardPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MonitoringDashboardResponse> getDashboardRecommendations(String username, int limit) {
        // 简化处理，实际应用中应该根据用户行为推荐相关仪表板
        return getPopularDashboards(limit);
    }

    /**
     * 转换为响应DTO
     */
    private MonitoringDashboardResponse convertToResponse(MonitoringDashboard dashboard) {
        // 转换config字符串为Map
        Map<String, Object> configMap = new HashMap<>();
        if (dashboard.getConfig() != null && !dashboard.getConfig().trim().isEmpty()) {
            try {
                configMap = objectMapper.readValue(dashboard.getConfig(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.warn("Failed to parse config JSON for dashboard {}: {}", dashboard.getId(), e.getMessage());
                // 如果解析失败，将原始字符串作为默认值
                configMap.put("raw", dashboard.getConfig());
            }
        }
        
        // 转换filter字符串为Map
        Map<String, Object> filterMap = new HashMap<>();
        if (dashboard.getFilter() != null && !dashboard.getFilter().trim().isEmpty()) {
            try {
                filterMap = objectMapper.readValue(dashboard.getFilter(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                log.warn("Failed to parse filter JSON for dashboard {}: {}", dashboard.getId(), e.getMessage());
                // 如果解析失败，将原始字符串作为默认值
                filterMap.put("raw", dashboard.getFilter());
            }
        }
        
        // 转换tags字符串为List
        List<String> tagList = new ArrayList<>();
        if (dashboard.getTags() != null && !dashboard.getTags().trim().isEmpty()) {
            try {
                // 如果tags是JSON数组格式
                if (dashboard.getTags().startsWith("[")) {
                    tagList = objectMapper.readValue(dashboard.getTags(), new TypeReference<List<String>>() {});
                } else {
                    // 如果tags是逗号分隔的字符串
                    tagList = Arrays.asList(dashboard.getTags().split(","));
                }
            } catch (Exception e) {
                log.warn("Failed to parse tags for dashboard {}: {}", dashboard.getId(), e.getMessage());
                // 如果解析失败，将原始字符串作为单个标签
                tagList = Arrays.asList(dashboard.getTags());
            }
        }
        
        return MonitoringDashboardResponse.builder()
                .id(dashboard.getId())
                .name(dashboard.getName())
                .description(dashboard.getDescription())
                .type(dashboard.getType() != null ? dashboard.getType().toString() : null)
                .isPublic(dashboard.getIsPublic())
                .config(configMap)
                .filters(filterMap)
                .tags(tagList)
                .refreshInterval(dashboard.getRefreshInterval())
                .creator(dashboard.getCreator())
                .viewCount(dashboard.getViewCount())
                .isFavorite(dashboard.getIsFavorite())
                .createdAt(dashboard.getCreateTime())
                .updatedAt(dashboard.getUpdateTime())
                .build();
    }
}