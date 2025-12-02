package com.opolis.service;

import com.opolis.entity.AlertRule;
import com.opolis.entity.MonitoringMetric;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 发送预警通知
     *
     * @param rule 预警规则
     * @param metric 监控指标
     */
    void sendAlertNotification(AlertRule rule, MonitoringMetric metric);

    /**
     * 发送邮件通知
     *
     * @param to 收件人
     * @param subject 主题
     * @param content 内容
     */
    void sendEmailNotification(String to, String subject, String content);

    /**
     * 发送Webhook通知
     *
     * @param url Webhook URL
     * @param data 数据
     */
    void sendWebhookNotification(String url, String data);

    /**
     * 发送短信通知
     *
     * @param phoneNumber 手机号
     * @param content 内容
     */
    void sendSmsNotification(String phoneNumber, String content);

    /**
     * 发送钉钉通知
     *
     * @param webhookUrl Webhook URL
     * @param content 内容
     */
    void sendDingTalkNotification(String webhookUrl, String content);

    /**
     * 发送企业微信通知
     *
     * @param webhookUrl Webhook URL
     * @param content 内容
     */
    void sendWeChatWorkNotification(String webhookUrl, String content);
}