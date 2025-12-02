# 数据库设计文档

## 概述

Auto Operator Polit 智能运维平台使用MySQL作为主数据库，Redis作为缓存。本文档详细描述了数据库表结构设计、关系及索引策略。

## 数据库表设计

### 1. 用户表 (user)

用于存储系统用户信息。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 用户ID |
| username | varchar | 50 | NOT NULL | | 用户名 |
| password | varchar | 100 | NOT NULL | | 密码 |
| nickname | varchar | 50 | | NULL | 昵称 |
| email | varchar | 100 | | NULL | 邮箱 |
| phone | varchar | 20 | | NULL | 手机号 |
| avatar | varchar | 255 | | NULL | 头像URL |
| status | tinyint | | NOT NULL | 1 | 状态：1-启用 0-禁用 |
| last_login_time | datetime | | | NULL | 最后登录时间 |
| last_login_ip | varchar | 50 | | NULL | 最后登录IP |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_username (username)
- KEY idx_email (email)

### 2. 角色表 (role)

用于存储系统角色信息。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 角色ID |
| name | varchar | 50 | NOT NULL | | 角色名称 |
| code | varchar | 50 | NOT NULL | | 角色编码 |
| description | varchar | 255 | | NULL | 角色描述 |
| status | tinyint | | NOT NULL | 1 | 状态：1-启用 0-禁用 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_code (code)

### 3. 用户角色关联表 (user_role)

用于存储用户与角色的关联关系。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 主键ID |
| user_id | bigint | | NOT NULL | | 用户ID |
| role_id | bigint | | NOT NULL | | 角色ID |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_user_role (user_id, role_id)
- KEY idx_user_id (user_id)
- KEY idx_role_id (role_id)

### 4. 服务器表 (server)

用于存储服务器信息。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 服务器ID |
| name | varchar | 100 | NOT NULL | | 服务器名称 |
| ip | varchar | 50 | NOT NULL | | IP地址 |
| port | int | | NOT NULL | 22 | 端口 |
| username | varchar | 50 | NOT NULL | | 用户名 |
| password | varchar | 255 | | NULL | 密码 |
| private_key | text | | | NULL | 私钥 |
| os_type | varchar | 20 | | NULL | 操作系统类型 |
| os_version | varchar | 50 | | NULL | 操作系统版本 |
| kernel_version | varchar | 100 | | NULL | 内核版本 |
| status | varchar | 20 | | NULL | 状态：ONLINE/OFFLINE |
| cpu_usage | decimal | 5,2 | | NULL | CPU使用率 |
| memory_usage | decimal | 5,2 | | NULL | 内存使用率 |
| disk_usage | decimal | 5,2 | | NULL | 磁盘使用率 |
| network_in | decimal | 10,2 | | NULL | 网络入流量(KB/s) |
| network_out | decimal | 10,2 | | NULL | 网络出流量(KB/s) |
| uptime | bigint | | | NULL | 运行时间(秒) |
| process_count | int | | | NULL | 进程数量 |
| group_id | bigint | | | NULL | 服务器分组ID |
| tags | varchar | 255 | | NULL | 标签，逗号分隔 |
| description | varchar | 255 | | NULL | 描述 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_ip_port (ip, port)
- KEY idx_group_id (group_id)
- KEY idx_status (status)

### 5. 服务器分组表 (server_group)

用于存储服务器分组信息。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 分组ID |
| name | varchar | 50 | NOT NULL | | 分组名称 |
| description | varchar | 255 | | NULL | 分组描述 |
| parent_id | bigint | | | NULL | 父分组ID |
| sort_order | int | | NOT NULL | 0 | 排序 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_parent_id (parent_id)

### 6. 批量任务表 (batch_task)

用于存储批量执行任务信息。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 任务ID |
| name | varchar | 100 | NOT NULL | | 任务名称 |
| description | varchar | 255 | | NULL | 任务描述 |
| command_type | varchar | 20 | NOT NULL | | 命令类型：COMMAND/SCRIPT |
| command | text | | | NULL | 命令 |
| script | text | | | NULL | 脚本内容 |
| execute_type | varchar | 20 | NOT NULL | | 执行类型：PARALLEL/SERIAL |
| timeout | int | | NOT NULL | 300 | 超时时间(秒) |
| status | varchar | 20 | NOT NULL | | 任务状态：PENDING/RUNNING/COMPLETED/FAILED/CANCELLED |
| success_count | int | | NOT NULL | 0 | 成功数量 |
| failure_count | int | | NOT NULL | 0 | 失败数量 |
| total_count | int | | NOT NULL | 0 | 总数量 |
| start_time | datetime | | | NULL | 开始时间 |
| end_time | datetime | | | NULL | 结束时间 |
| duration | int | | | NULL | 执行时长(秒) |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_status (status)
- KEY idx_creator (creator)
- KEY idx_create_time (create_time)

### 7. 批量任务服务器关联表 (batch_task_server)

用于存储批量任务与服务器的关联关系。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 主键ID |
| task_id | bigint | | NOT NULL | | 任务ID |
| server_id | bigint | | NOT NULL | | 服务器ID |
| sort_order | int | | NOT NULL | 0 | 排序 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_task_server (task_id, server_id)
- KEY idx_task_id (task_id)
- KEY idx_server_id (server_id)

### 8. 批量任务执行记录表 (batch_task_record)

用于存储批量任务执行记录。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 记录ID |
| task_id | bigint | | NOT NULL | | 任务ID |
| server_id | bigint | | NOT NULL | | 服务器ID |
| server_name | varchar | 100 | | NULL | 服务器名称 |
| server_ip | varchar | 50 | | NULL | 服务器IP |
| command | text | | | NULL | 执行命令 |
| status | varchar | 20 | NOT NULL | | 执行状态：PENDING/RUNNING/SUCCESS/FAILED/TIMEOUT |
| exit_code | int | | | NULL | 退出码 |
| output | longtext | | | NULL | 输出内容 |
| error | longtext | | | NULL | 错误信息 |
| start_time | datetime | | | NULL | 开始时间 |
| end_time | datetime | | | NULL | 结束时间 |
| duration | int | | | NULL | 执行时长(秒) |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_task_id (task_id)
- KEY idx_server_id (server_id)
- KEY idx_status (status)

### 9. 监控指标表 (monitoring_metric)

用于存储监控指标配置。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 指标ID |
| name | varchar | 100 | NOT NULL | | 指标名称 |
| description | varchar | 255 | | NULL | 指标描述 |
| type | varchar | 20 | NOT NULL | | 指标类型：NUMBER/PERCENTAGE/BOOLEAN/TEXT |
| unit | varchar | 20 | | NULL | 单位 |
| server_id | bigint | | | NULL | 服务器ID |
| service_id | bigint | | | NULL | 服务ID |
| tags | varchar | 255 | | NULL | 标签，逗号分隔 |
| collect_interval | int | | NOT NULL | 60 | 采集间隔(秒) |
| retention_days | int | | NOT NULL | 30 | 保留天数 |
| enabled | tinyint | | NOT NULL | 1 | 是否启用：1-启用 0-禁用 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_server_id (server_id)
- KEY idx_service_id (service_id)
- KEY idx_enabled (enabled)

### 10. 监控指标数据表 (monitoring_metric_data)

用于存储监控指标数据。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 数据ID |
| metric_id | bigint | | NOT NULL | | 指标ID |
| value | varchar | 100 | NOT NULL | | 指标值 |
| timestamp | datetime | | NOT NULL | | 时间戳 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_metric_timestamp (metric_id, timestamp)
- KEY idx_metric_id (metric_id)
- KEY idx_timestamp (timestamp)

### 11. 预警规则表 (alert_rule)

用于存储预警规则配置。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 规则ID |
| name | varchar | 100 | NOT NULL | | 规则名称 |
| description | varchar | 255 | | NULL | 规则描述 |
| metric_name | varchar | 100 | NOT NULL | | 指标名称 |
| condition | varchar | 20 | NOT NULL | | 条件：GREATER_THAN/LESS_THAN/EQUAL/NOT_EQUAL/CONTAINS/NOT_CONTAINS |
| threshold | varchar | 100 | NOT NULL | | 阈值 |
| severity | varchar | 20 | NOT NULL | | 严重级别：INFO/WARNING/ERROR/CRITICAL |
| server_id | bigint | | | NULL | 服务器ID |
| service_id | bigint | | | NULL | 服务ID |
| execute_frequency | varchar | 50 | NOT NULL | | 执行频率(cron表达式) |
| notification_config | text | | | NULL | 通知配置(JSON格式) |
| enabled | tinyint | | NOT NULL | 1 | 是否启用：1-启用 0-禁用 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_metric_name (metric_name)
- KEY idx_server_id (server_id)
- KEY idx_service_id (service_id)
- KEY idx_enabled (enabled)

### 12. 预警记录表 (alert_record)

用于存储预警记录。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 记录ID |
| rule_id | bigint | | NOT NULL | | 规则ID |
| rule_name | varchar | 100 | | NULL | 规则名称 |
| server_id | bigint | | | NULL | 服务器ID |
| service_id | bigint | | | NULL | 服务ID |
| metric_name | varchar | 100 | | NULL | 指标名称 |
| current_value | varchar | 100 | | NULL | 当前值 |
| threshold | varchar | 100 | | NULL | 阈值 |
| severity | varchar | 20 | | NULL | 严重级别 |
| message | varchar | 255 | | NULL | 预警消息 |
| details | text | | | NULL | 预警详情 |
| status | varchar | 20 | NOT NULL | | 状态：ACTIVE/RESOLVED/SUPPRESSED |
| notification_sent | tinyint | | NOT NULL | 0 | 是否已发送通知：1-已发送 0-未发送 |
| resolver | varchar | 50 | | NULL | 解决人 |
| resolve_time | datetime | | | NULL | 解决时间 |
| resolve_remark | varchar | 255 | | NULL | 解决备注 |
| suppressor | varchar | 50 | | NULL | 抑制人 |
| suppress_time | datetime | | | NULL | 抑制时间 |
| suppress_remark | varchar | 255 | | NULL | 抑制备注 |
| suppress_expire_time | datetime | | | NULL | 抑制到期时间 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_rule_id (rule_id)
- KEY idx_server_id (server_id)
- KEY idx_service_id (service_id)
- KEY idx_status (status)
- KEY idx_create_time (create_time)

### 13. 监控仪表板表 (monitoring_dashboard)

用于存储监控仪表板配置。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 仪表板ID |
| name | varchar | 100 | NOT NULL | | 仪表板名称 |
| description | varchar | 255 | | NULL | 仪表板描述 |
| type | varchar | 20 | NOT NULL | | 类型：SYSTEM/CUSTOM |
| public | tinyint | | NOT NULL | 0 | 是否公开：1-公开 0-私有 |
| tags | varchar | 255 | | NULL | 标签，逗号分隔 |
| config | longtext | | | NULL | 仪表板配置(JSON格式) |
| view_count | int | | NOT NULL | 0 | 查看次数 |
| favorite_count | int | | NOT NULL | 0 | 收藏次数 |
| creator | varchar | 50 | | NULL | 创建人 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_type (type)
- KEY idx_public (public)
- KEY idx_creator (creator)

### 14. 仪表板收藏表 (dashboard_favorite)

用于存储用户对仪表板的收藏记录。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 主键ID |
| dashboard_id | bigint | | NOT NULL | | 仪表板ID |
| user_id | bigint | | NOT NULL | | 用户ID |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- UNIQUE KEY uk_dashboard_user (dashboard_id, user_id)
- KEY idx_dashboard_id (dashboard_id)
- KEY idx_user_id (user_id)

### 15. 聊天会话表 (chat_session)

用于存储自然语言助手的聊天会话。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | varchar | 50 | NOT NULL | | 会话ID |
| user_id | bigint | | NOT NULL | | 用户ID |
| title | varchar | 100 | | NULL | 会话标题 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | | NOT NULL | CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_user_id (user_id)

### 16. 聊天消息表 (chat_message)

用于存储自然语言助手的聊天消息。

| 字段名 | 类型 | 长度 | 是否为空 | 默认值 | 注释 |
|--------|------|------|----------|--------|------|
| id | bigint | | NOT NULL | AUTO_INCREMENT | 消息ID |
| session_id | varchar | 50 | NOT NULL | | 会话ID |
| role | varchar | 20 | NOT NULL | | 角色：USER/ASSISTANT |
| content | text | | NOT NULL | | 消息内容 |
| create_time | datetime | | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**索引**:
- PRIMARY KEY (id)
- KEY idx_session_id (session_id)
- KEY idx_create_time (create_time)

## 数据库关系图

```
用户表 (user)
    |
    |-- 用户角色关联表 (user_role)
    |       |
    |       |-- 角色表 (role)
    |
    |-- 服务器表 (server)
    |       |
    |       |-- 服务器分组表 (server_group)
    |       |
    |       |-- 监控指标表 (monitoring_metric)
    |       |       |
    |       |       |-- 监控指标数据表 (monitoring_metric_data)
    |       |
    |       |-- 预警规则表 (alert_rule)
    |       |       |
    |       |       |-- 预警记录表 (alert_record)
    |
    |-- 批量任务表 (batch_task)
    |       |
    |       |-- 批量任务服务器关联表 (batch_task_server)
    |       |       |
    |       |       |-- 服务器表 (server)
    |       |
    |       |-- 批量任务执行记录表 (batch_task_record)
    |
    |-- 监控仪表板表 (monitoring_dashboard)
    |       |
    |       |-- 仪表板收藏表 (dashboard_favorite)
    |
    |-- 聊天会话表 (chat_session)
    |       |
    |       |-- 聊天消息表 (chat_message)
```

## 索引策略

### 1. 主键索引

所有表都使用自增ID作为主键，确保数据唯一性和高效查询。

### 2. 唯一索引

- 用户表：username
- 角色表：code
- 服务器表：ip, port
- 用户角色关联表：user_id, role_id
- 批量任务服务器关联表：task_id, server_id
- 监控指标数据表：metric_id, timestamp
- 仪表板收藏表：dashboard_id, user_id

### 3. 普通索引

- 外键字段：如user_id, role_id, server_id等
- 状态字段：如status, enabled等
- 时间字段：如create_time, update_time等
- 查询频繁字段：如username, email等

## 数据分区策略

对于大数据量表，采用以下分区策略：

### 1. 监控指标数据表 (monitoring_metric_data)

按时间进行分区，每月一个分区，便于数据清理和查询优化。

```sql
PARTITION BY RANGE (TO_DAYS(create_time)) (
    PARTITION p202401 VALUES LESS THAN (TO_DAYS('2024-02-01')),
    PARTITION p202402 VALUES LESS THAN (TO_DAYS('2024-03-01')),
    PARTITION p202403 VALUES LESS THAN (TO_DAYS('2024-04-01')),
    ...
    PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

### 2. 预警记录表 (alert_record)

按时间进行分区，每月一个分区，便于数据清理和查询优化。

```sql
PARTITION BY RANGE (TO_DAYS(create_time)) (
    PARTITION p202401 VALUES LESS THAN (TO_DAYS('2024-02-01')),
    PARTITION p202402 VALUES LESS THAN (TO_DAYS('2024-03-01')),
    PARTITION p202403 VALUES LESS THAN (TO_DAYS('2024-04-01')),
    ...
    PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

## 数据保留策略

### 1. 监控指标数据

根据监控指标的retention_days配置，定期清理过期数据。默认保留30天。

### 2. 预警记录

已解决的预警记录保留90天，未解决的预警记录永久保留。

### 3. 批量任务执行记录

批量任务执行记录保留180天。

### 4. 聊天消息

聊天消息保留90天。

## 数据库初始化脚本

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS auto_operator_polit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE auto_operator_polit;

-- 创建用户表
CREATE TABLE IF NOT EXISTS user (
    id bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username varchar(50) NOT NULL COMMENT '用户名',
    password varchar(100) NOT NULL COMMENT '密码',
    nickname varchar(50) DEFAULT NULL COMMENT '昵称',
    email varchar(100) DEFAULT NULL COMMENT '邮箱',
    phone varchar(20) DEFAULT NULL COMMENT '手机号',
    avatar varchar(255) DEFAULT NULL COMMENT '头像URL',
    status tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    last_login_time datetime DEFAULT NULL COMMENT '最后登录时间',
    last_login_ip varchar(50) DEFAULT NULL COMMENT '最后登录IP',
    creator varchar(50) DEFAULT NULL COMMENT '创建人',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 创建角色表
CREATE TABLE IF NOT EXISTS role (
    id bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    name varchar(50) NOT NULL COMMENT '角色名称',
    code varchar(50) NOT NULL COMMENT '角色编码',
    description varchar(255) DEFAULT NULL COMMENT '角色描述',
    status tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    creator varchar(50) DEFAULT NULL COMMENT '创建人',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 创建用户角色关联表
CREATE TABLE IF NOT EXISTS user_role (
    id bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id bigint NOT NULL COMMENT '用户ID',
    role_id bigint NOT NULL COMMENT '角色ID',
    creator varchar(50) DEFAULT NULL COMMENT '创建人',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 插入默认管理员用户
INSERT INTO user (username, password, nickname, email, status, creator) 
VALUES ('admin', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWy', '管理员', 'admin@example.com', 1, 'system');

-- 插入默认角色
INSERT INTO role (name, code, description, status, creator) 
VALUES ('超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限', 1, 'system'),
       ('管理员', 'ADMIN', '系统管理员，拥有大部分权限', 1, 'system'),
       ('操作员', 'OPERATOR', '系统操作员，拥有操作权限', 1, 'system'),
       ('只读用户', 'READER', '只读用户，只有查看权限', 1, 'system');

-- 关联管理员用户与超级管理员角色
INSERT INTO user_role (user_id, role_id, creator) 
VALUES (1, 1, 'system');

-- 创建其他表...
-- (此处省略其他表的创建语句，实际项目中应包含所有表的创建语句)
```

## 数据库优化建议

1. **合理使用索引**：根据查询频率和数据量，为常用查询字段添加索引，避免过多索引影响写入性能。

2. **定期维护**：定期执行ANALYZE TABLE和OPTIMIZE TABLE，保持统计信息准确和空间回收。

3. **监控慢查询**：开启慢查询日志，定期分析并优化慢查询。

4. **读写分离**：对于高并发场景，考虑使用主从复制实现读写分离。

5. **连接池配置**：合理配置数据库连接池参数，避免连接过多或过少。

6. **缓存策略**：对于热点数据，使用Redis等缓存系统减轻数据库压力。

7. **分库分表**：当单表数据量过大时，考虑分库分表策略。