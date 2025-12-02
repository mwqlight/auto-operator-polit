package com.opolis.service;

import com.opolis.dto.request.AlertRuleCreateRequest;
import com.opolis.dto.response.AlertRuleListResponse;
import com.opolis.dto.response.AlertRuleResponse;
import com.opolis.entity.AlertRule;

import java.util.List;
import java.util.Map;

/**
 * 预警规则服务接口
 */
public interface AlertRuleService {

    /**
     * 创建预警规则
     *
     * @param request 创建请求
     * @return 预警规则响应
     */
    AlertRuleResponse createRule(AlertRuleCreateRequest request);

    /**
     * 更新预警规则
     *
     * @param id      预警规则ID
     * @param request 更新请求
     * @return 预警规则响应
     */
    AlertRuleResponse updateRule(Long id, AlertRuleCreateRequest request);

    /**
     * 删除预警规则
     *
     * @param id 预警规则ID
     */
    void deleteRule(Long id);

    /**
     * 根据ID获取预警规则
     *
     * @param id 预警规则ID
     * @return 预警规则响应
     */
    AlertRuleResponse getRuleById(Long id);

    /**
     * 根据名称获取预警规则
     *
     * @param name 预警规则名称
     * @return 预警规则响应
     */
    AlertRuleResponse getRuleByName(String name);

    /**
     * 分页查询预警规则
     *
     * @param page      页码
     * @param size      每页大小
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param name      规则名称
     * @param metricName 指标名称
     * @param status    规则状态
     * @param severity  严重级别
     * @return 预警规则列表响应
     */
    AlertRuleListResponse getRulesByPage(int page, int size, Long serverId, Long serviceId,
                                        String name, String metricName, String status, String severity);

    /**
     * 根据状态查询预警规则
     *
     * @param status 规则状态
     * @return 预警规则列表
     */
    List<AlertRuleResponse> getRulesByStatus(String status);

    /**
     * 根据指标名称查询预警规则
     *
     * @param metricName 指标名称
     * @return 预警规则列表
     */
    List<AlertRuleResponse> getRulesByMetricName(String metricName);

    /**
     * 根据服务器ID查询预警规则
     *
     * @param serverId 服务器ID
     * @return 预警规则列表
     */
    List<AlertRuleResponse> getRulesByServerId(Long serverId);

    /**
     * 根据服务ID查询预警规则
     *
     * @param serviceId 服务ID
     * @return 预警规则列表
     */
    List<AlertRuleResponse> getRulesByServiceId(Long serviceId);

    /**
     * 根据严重级别查询预警规则
     *
     * @param severity 严重级别
     * @return 预警规则列表
     */
    List<AlertRuleResponse> getRulesBySeverity(String severity);

    /**
     * 获取启用的预警规则
     *
     * @return 启用的预警规则列表
     */
    List<AlertRuleResponse> getEnabledRules();

    /**
     * 启用预警规则
     *
     * @param id 预警规则ID
     * @return 预警规则响应
     */
    AlertRuleResponse enableRule(Long id);

    /**
     * 禁用预警规则
     *
     * @param id 预警规则ID
     * @return 预警规则响应
     */
    AlertRuleResponse disableRule(Long id);

    /**
     * 获取预警规则统计信息
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 统计信息
     */
    Map<String, Object> getRuleStatistics(Long serverId, Long serviceId);

    /**
     * 获取预警规则指标统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 指标统计
     */
    Map<String, Object> getRuleMetricStatistics(Long serverId, Long serviceId);

    /**
     * 获取最近创建的预警规则
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @param limit     限制数量
     * @return 预警规则列表
     */
    List<AlertRuleResponse> getRecentRules(Long serverId, Long serviceId, int limit);

    /**
     * 检查规则名称是否存在
     *
     * @param name 规则名称
     * @param id   规则ID（排除自身）
     * @return 是否存在
     */
    boolean isRuleNameExists(String name, Long id);

    /**
     * 获取相似预警规则
     *
     * @param metricName 指标名称
     * @param serverId   服务器ID
     * @param serviceId  服务ID
     * @param threshold  阈值
     * @param operator   操作符
     * @return 相似规则列表
     */
    List<AlertRuleResponse> getSimilarRules(String metricName, Long serverId, Long serviceId,
                                           double threshold, String operator);

    /**
     * 获取预警规则执行频率统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 执行频率统计
     */
    Map<String, Object> getRuleExecutionStatistics(Long serverId, Long serviceId);

    /**
     * 获取预警规则严重级别分布
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 严重级别分布
     */
    Map<String, Object> getRuleSeverityDistribution(Long serverId, Long serviceId);

    /**
     * 获取预警规则通知配置统计
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 通知配置统计
     */
    Map<String, Object> getRuleNotificationStatistics(Long serverId, Long serviceId);

    /**
     * 批量创建预警规则
     *
     * @param requests 创建请求列表
     * @return 预警规则响应列表
     */
    List<AlertRuleResponse> batchCreateRules(List<AlertRuleCreateRequest> requests);

    /**
     * 测试预警规则
     *
     * @param id 预警规则ID
     * @return 测试结果
     */
    Map<String, Object> testRule(Long id);

    /**
     * 复制预警规则
     *
     * @param id   预警规则ID
     * @param name 新规则名称
     * @return 新预警规则响应
     */
    AlertRuleResponse copyRule(Long id, String name);

    /**
     * 导出预警规则
     *
     * @param serverId  服务器ID
     * @param serviceId 服务ID
     * @return 导出数据
     */
    byte[] exportRules(Long serverId, Long serviceId);

    /**
     * 导入预警规则
     *
     * @param data 导入数据
     * @return 导入结果
     */
    Map<String, Object> importRules(byte[] data);
}