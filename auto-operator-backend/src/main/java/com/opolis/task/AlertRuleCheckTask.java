package com.opolis.task;

import com.opolis.entity.AlertRule;
import com.opolis.entity.MonitoringMetric;
import com.opolis.service.AlertRecordService;
import com.opolis.service.AlertRuleService;
import com.opolis.service.MonitoringMetricService;
import com.opolis.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预警规则检查定时任务
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AlertRuleCheckTask {

    private final AlertRuleService alertRuleService;
    private final MonitoringMetricService monitoringMetricService;
    private final AlertRecordService alertRecordService;
    private final NotificationService notificationService;

    /**
     * 每分钟检查一次预警规则
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkAlertRules() {
        log.debug("开始执行预警规则检查任务");
        try {
            // 获取所有启用的预警规则
            List<AlertRule> enabledRules = alertRuleService.getEnabledRules();
            
            // 检查每个规则
            checkRules(enabledRules);
            
            log.debug("预警规则检查任务执行完成");
        } catch (Exception e) {
            log.error("预警规则检查任务执行失败", e);
        }
    }

    /**
     * 检查指定规则列表
     */
    private void checkRules(List<AlertRule> rules) {
        for (AlertRule rule : rules) {
            try {
                checkRule(rule);
            } catch (Exception e) {
                log.error("检查预警规则失败，规则ID: {}", rule.getId(), e);
            }
        }
    }

    /**
     * 检查单个预警规则
     */
    private void checkRule(AlertRule rule) {
        // 获取最新的监控指标值
        MonitoringMetric latestMetric = monitoringMetricService.getLatestMetricByName(rule.getMetricName());
        
        if (latestMetric == null) {
            log.debug("未找到指标数据，指标名称: {}", rule.getMetricName());
            return;
        }
        
        // 检查是否满足预警条件
        boolean isTriggered = evaluateCondition(latestMetric.getValue(), rule.getCondition(), rule.getThreshold());
        
        if (isTriggered) {
            // 检查是否已有活跃的预警记录
            boolean hasActiveRecord = alertRecordService.hasActiveRecordByRuleId(rule.getId());
            
            if (!hasActiveRecord) {
                // 创建预警记录
                alertRecordService.createRecord(
                        rule.getId(),
                        rule.getServerId(),
                        rule.getServiceId(),
                        rule.getMetricName(),
                        latestMetric.getValue(),
                        rule.getThreshold(),
                        rule.getSeverity(),
                        generateAlertMessage(rule, latestMetric),
                        generateAlertDetails(rule, latestMetric),
                        false,
                        "system"
                );
                
                // 发送通知
                notificationService.sendAlertNotification(rule, latestMetric);
                
                log.info("预警触发，规则ID: {}, 指标值: {}, 阈值: {}", 
                        rule.getId(), latestMetric.getValue(), rule.getThreshold());
            }
        }
    }

    /**
     * 评估条件
     */
    private boolean evaluateCondition(Double value, String condition, Double threshold) {
        switch (condition) {
            case ">":
                return value > threshold;
            case "<":
                return value < threshold;
            case ">=":
                return value >= threshold;
            case "<=":
                return value <= threshold;
            case "==":
                return value.equals(threshold);
            case "!=":
                return !value.equals(threshold);
            default:
                log.warn("未知的预警条件: {}", condition);
                return false;
        }
    }

    /**
     * 生成预警消息
     */
    private String generateAlertMessage(AlertRule rule, MonitoringMetric metric) {
        return String.format("%s: %s当前值%s，超过阈值%s", 
                rule.getName(), 
                metric.getName(), 
                metric.getValue(), 
                rule.getThreshold());
    }

    /**
     * 生成预警详情
     */
    private String generateAlertDetails(AlertRule rule, MonitoringMetric metric) {
        StringBuilder details = new StringBuilder();
        details.append("规则名称: ").append(rule.getName()).append("\n");
        details.append("指标名称: ").append(metric.getName()).append("\n");
        details.append("当前值: ").append(metric.getValue()).append("\n");
        details.append("阈值: ").append(rule.getThreshold()).append("\n");
        details.append("服务器ID: ").append(metric.getServerId()).append("\n");
        details.append("服务ID: ").append(metric.getServiceId()).append("\n");
        details.append("时间: ").append(metric.getCreatedAt()).append("\n");
        
        return details.toString();
    }



    /**
     * 每天凌晨1点清理过期的预警记录
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void cleanupExpiredAlertRecords() {
        log.info("开始清理过期的预警记录");
        try {
            alertRecordService.cleanupExpiredRecords(30); // 保留30天
            log.info("过期预警记录清理完成");
        } catch (Exception e) {
            log.error("清理过期预警记录失败", e);
        }
    }

    /**
     * 每天凌晨2点清理过期的监控指标数据
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredMetrics() {
        log.info("开始清理过期的监控指标数据");
        try {
            monitoringMetricService.cleanupExpiredMetrics(90); // 保留90天
            log.info("过期监控指标数据清理完成");
        } catch (Exception e) {
            log.error("清理过期监控指标数据失败", e);
        }
    }
}