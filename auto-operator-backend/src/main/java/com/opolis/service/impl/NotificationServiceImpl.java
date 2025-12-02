package com.opolis.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.opolis.entity.AlertRule;
import com.opolis.entity.MonitoringMetric;
import com.opolis.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessage;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${notification.email.from:noreply@opolis.com}")
    private String emailFrom;

    @Value("${notification.sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${notification.dingtalk.enabled:false}")
    private boolean dingTalkEnabled;

    @Value("${notification.wechat-work.enabled:false}")
    private boolean weChatWorkEnabled;

    @Override
    public void sendAlertNotification(AlertRule rule, MonitoringMetric metric) {
        try {
            // 解析通知配置
            Map<String, Object> notificationConfig = objectMapper.readValue(
                    rule.getNotificationConfig(), Map.class);
            
            // 发送邮件通知
            if (notificationConfig.containsKey("email")) {
                @SuppressWarnings("unchecked")
                List<String> emails = (List<String>) notificationConfig.get("email");
                for (String email : emails) {
                    sendEmailNotification(email, generateSubject(rule, metric), generateContent(rule, metric));
                }
            }
            
            // 发送Webhook通知
            if (notificationConfig.containsKey("webhook")) {
                @SuppressWarnings("unchecked")
                List<String> webhooks = (List<String>) notificationConfig.get("webhook");
                for (String webhook : webhooks) {
                    sendWebhookNotification(webhook, generateWebhookData(rule, metric));
                }
            }
            
            // 发送短信通知
            if (notificationConfig.containsKey("sms") && smsEnabled) {
                @SuppressWarnings("unchecked")
                List<String> phoneNumbers = (List<String>) notificationConfig.get("sms");
                for (String phoneNumber : phoneNumbers) {
                    sendSmsNotification(phoneNumber, generateSmsContent(rule, metric));
                }
            }
            
            // 发送钉钉通知
            if (notificationConfig.containsKey("dingtalk") && dingTalkEnabled) {
                String webhookUrl = (String) notificationConfig.get("dingtalk");
                sendDingTalkNotification(webhookUrl, generateDingTalkContent(rule, metric));
            }
            
            // 发送企业微信通知
            if (notificationConfig.containsKey("wechat-work") && weChatWorkEnabled) {
                String webhookUrl = (String) notificationConfig.get("wechat-work");
                sendWeChatWorkNotification(webhookUrl, generateWeChatWorkContent(rule, metric));
            }
            
        } catch (Exception e) {
            log.error("发送预警通知失败，规则ID: {}", rule.getId(), e);
        }
    }

    @Override
    public void sendEmailNotification(String to, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailFrom);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            
            mailSender.send(message);
            log.info("邮件通知发送成功，收件人: {}", to);
        } catch (Exception e) {
            log.error("邮件通知发送失败，收件人: {}", to, e);
        }
    }

    @Override
    public void sendWebhookNotification(String url, String data) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(data, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            log.info("Webhook通知发送成功，URL: {}, 响应状态: {}", url, response.getStatusCode());
        } catch (Exception e) {
            log.error("Webhook通知发送失败，URL: {}", url, e);
        }
    }

    @Override
    public void sendSmsNotification(String phoneNumber, String content) {
        // 这里需要根据实际使用的短信服务商实现
        // 例如：阿里云短信、腾讯云短信等
        log.info("发送短信通知，手机号: {}, 内容: {}", phoneNumber, content);
    }

    @Override
    public void sendDingTalkNotification(String webhookUrl, String content) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "markdown");
            
            Map<String, Object> markdown = new HashMap<>();
            markdown.put("title", "预警通知");
            markdown.put("text", content);
            message.put("markdown", markdown);
            
            String data = objectMapper.writeValueAsString(message);
            sendWebhookNotification(webhookUrl, data);
            
            log.info("钉钉通知发送成功");
        } catch (Exception e) {
            log.error("钉钉通知发送失败", e);
        }
    }

    @Override
    public void sendWeChatWorkNotification(String webhookUrl, String content) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "markdown");
            
            Map<String, Object> markdown = new HashMap<>();
            markdown.put("content", content);
            message.put("markdown", markdown);
            
            String data = objectMapper.writeValueAsString(message);
            sendWebhookNotification(webhookUrl, data);
            
            log.info("企业微信通知发送成功");
        } catch (Exception e) {
            log.error("企业微信通知发送失败", e);
        }
    }

    /**
     * 生成邮件主题
     */
    private String generateSubject(AlertRule rule, MonitoringMetric metric) {
        return String.format("[预警] %s - %s", rule.getName(), metric.getServerId());
    }

    /**
     * 生成邮件内容
     */
    private String generateContent(AlertRule rule, MonitoringMetric metric) {
        StringBuilder content = new StringBuilder();
        content.append("预警规则: ").append(rule.getName()).append("\n");
        content.append("指标名称: ").append(metric.getName()).append("\n");
        content.append("当前值: ").append(metric.getValue()).append("\n");
        content.append("阈值: ").append(rule.getThreshold()).append("\n");
        content.append("严重级别: ").append(rule.getSeverity()).append("\n");
        content.append("服务器ID: ").append(metric.getServerId()).append("\n");
        content.append("服务ID: ").append(metric.getServiceId()).append("\n");
        content.append("时间: ").append(metric.getTimestamp()).append("\n");
        content.append("描述: ").append(rule.getDescription()).append("\n");
        
        return content.toString();
    }

    /**
     * 生成Webhook数据
     */
    private String generateWebhookData(AlertRule rule, MonitoringMetric metric) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("ruleId", rule.getId());
            data.put("ruleName", rule.getName());
            data.put("metricName", metric.getName());
            data.put("currentValue", metric.getValue());
            data.put("threshold", rule.getThreshold());
            data.put("severity", rule.getSeverity());
            data.put("serverId", metric.getServerId());
            data.put("serviceId", metric.getServiceId());
            data.put("timestamp", metric.getTimestamp());
            data.put("description", rule.getDescription());
            
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.error("生成Webhook数据失败", e);
            return "{}";
        }
    }

    /**
     * 生成短信内容
     */
    private String generateSmsContent(AlertRule rule, MonitoringMetric metric) {
        return String.format("【预警】%s: %s当前值%s，超过阈值%s", 
                rule.getName(), 
                metric.getName(), 
                metric.getValue(), 
                rule.getThreshold());
    }

    /**
     * 生成钉钉内容
     */
    private String generateDingTalkContent(AlertRule rule, MonitoringMetric metric) {
        StringBuilder content = new StringBuilder();
        content.append("## 预警通知\n\n");
        content.append("**规则名称**: ").append(rule.getName()).append("\n\n");
        content.append("**指标名称**: ").append(metric.getName()).append("\n\n");
        content.append("**当前值**: ").append(metric.getValue()).append("\n\n");
        content.append("**阈值**: ").append(rule.getThreshold()).append("\n\n");
        content.append("**严重级别**: ").append(rule.getSeverity()).append("\n\n");
        content.append("**服务器ID**: ").append(metric.getServerId()).append("\n\n");
        content.append("**服务ID**: ").append(metric.getServiceId()).append("\n\n");
        content.append("**时间**: ").append(metric.getTimestamp()).append("\n\n");
        content.append("**描述**: ").append(rule.getDescription()).append("\n\n");
        
        return content.toString();
    }

    /**
     * 生成企业微信内容
     */
    private String generateWeChatWorkContent(AlertRule rule, MonitoringMetric metric) {
        return generateDingTalkContent(rule, metric); // 格式相同
    }
}