package com.opolis.service;

import com.opolis.dto.response.MonitoringDashboardListResponse;
import com.opolis.dto.response.MonitoringDashboardResponse;
import com.opolis.entity.MonitoringDashboard;

import java.util.List;
import java.util.Map;

/**
 * 监控仪表板服务接口
 */
public interface MonitoringDashboardService {

    /**
     * 创建监控仪表板
     *
     * @param name        仪表板名称
     * @param description 描述
     * @param type        仪表板类型
     * @param isPublic    是否公开
     * @param config      配置
     * @param filter      过滤条件
     * @param tags        标签列表
     * @param refreshInterval 刷新间隔
     * @param creator     创建者
     * @return 监控仪表板响应
     */
    MonitoringDashboardResponse createDashboard(String name, String description, String type,
                                               boolean isPublic, String config, String filter,
                                               List<String> tags, int refreshInterval, String creator);

    /**
     * 更新监控仪表板
     *
     * @param id          仪表板ID
     * @param name        仪表板名称
     * @param description 描述
     * @param type        仪表板类型
     * @param isPublic    是否公开
     * @param config      配置
     * @param filter      过滤条件
     * @param tags        标签列表
     * @param refreshInterval 刷新间隔
     * @return 监控仪表板响应
     */
    MonitoringDashboardResponse updateDashboard(Long id, String name, String description, String type,
                                               boolean isPublic, String config, String filter,
                                               List<String> tags, int refreshInterval);

    /**
     * 删除监控仪表板
     *
     * @param id 仪表板ID
     */
    void deleteDashboard(Long id);

    /**
     * 根据ID获取监控仪表板
     *
     * @param id 仪表板ID
     * @return 监控仪表板响应
     */
    MonitoringDashboardResponse getDashboardById(Long id);

    /**
     * 分页查询监控仪表板
     *
     * @param page   页码
     * @param size   每页大小
     * @param name   仪表板名称
     * @param type   仪表板类型
     * @param isPublic 是否公开
     * @param creator 创建者
     * @param tag    标签
     * @return 监控仪表板列表响应
     */
    MonitoringDashboardListResponse getDashboardsByPage(int page, int size, String name, String type,
                                                       Boolean isPublic, String creator, String tag);

    /**
     * 根据名称获取监控仪表板
     *
     * @param name 仪表板名称
     * @return 监控仪表板响应
     */
    MonitoringDashboardResponse getDashboardByName(String name);

    /**
     * 根据类型获取监控仪表板
     *
     * @param type 仪表板类型
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getDashboardsByType(String type);

    /**
     * 获取公开的监控仪表板
     *
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getPublicDashboards();

    /**
     * 根据创建者获取监控仪表板
     *
     * @param creator 创建者
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getDashboardsByCreator(String creator);

    /**
     * 根据标签获取监控仪表板
     *
     * @param tag 标签
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getDashboardsByTag(String tag);

    /**
     * 获取热门的监控仪表板
     *
     * @param limit 限制数量
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getPopularDashboards(int limit);

    /**
     * 获取最近的监控仪表板
     *
     * @param limit 限制数量
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getRecentDashboards(int limit);

    /**
     * 增加仪表板查看次数
     *
     * @param id 仪表板ID
     */
    void incrementViewCount(Long id);

    /**
     * 收藏仪表板
     *
     * @param id       仪表板ID
     * @param username 用户名
     */
    void favoriteDashboard(Long id, String username);

    /**
     * 取消收藏仪表板
     *
     * @param id       仪表板ID
     * @param username 用户名
     */
    void unfavoriteDashboard(Long id, String username);

    /**
     * 检查是否已收藏仪表板
     *
     * @param id       仪表板ID
     * @param username 用户名
     * @return 是否已收藏
     */
    boolean isFavoriteDashboard(Long id, String username);

    /**
     * 获取用户收藏的仪表板
     *
     * @param username 用户名
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getFavoriteDashboards(String username);

    /**
     * 复制仪表板
     *
     * @param id       仪表板ID
     * @param newName  新名称
     * @param creator  创建者
     * @return 新的监控仪表板响应
     */
    MonitoringDashboardResponse copyDashboard(Long id, String newName, String creator);

    /**
     * 导出仪表板
     *
     * @param id 仪表板ID
     * @return 导出数据
     */
    String exportDashboard(Long id);

    /**
     * 导入仪表板
     *
     * @param data 导入数据
     * @param creator 创建者
     * @return 监控仪表板响应
     */
    MonitoringDashboardResponse importDashboard(String data, String creator);

    /**
     * 获取仪表板统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getDashboardStatistics();

    /**
     * 获取仪表板类型统计
     *
     * @return 类型统计
     */
    Map<String, Object> getDashboardTypeStatistics();

    /**
     * 获取仪表板创建者统计
     *
     * @return 创建者统计
     */
    Map<String, Object> getDashboardCreatorStatistics();

    /**
     * 获取仪表板标签统计
     *
     * @return 标签统计
     */
    Map<String, Object> getDashboardTagStatistics();

    /**
     * 获取仪表板查看统计
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 查看统计
     */
    Map<String, Object> getDashboardViewStatistics(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取仪表板收藏统计
     *
     * @return 收藏统计
     */
    Map<String, Object> getDashboardFavoriteStatistics();

    /**
     * 批量删除监控仪表板
     *
     * @param ids 仪表板ID列表
     * @return 删除结果
     */
    Map<String, Object> batchDeleteDashboards(List<Long> ids);

    /**
     * 批量更新仪表板可见性
     *
     * @param ids      仪表板ID列表
     * @param isPublic 是否公开
     * @return 更新结果
     */
    Map<String, Object> batchUpdateDashboardVisibility(List<Long> ids, boolean isPublic);

    /**
     * 搜索仪表板
     *
     * @param keyword 关键词
     * @param limit   限制数量
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> searchDashboards(String keyword, int limit);

    /**
     * 获取仪表板推荐
     *
     * @param username 用户名
     * @param limit    限制数量
     * @return 监控仪表板列表
     */
    List<MonitoringDashboardResponse> getDashboardRecommendations(String username, int limit);
}