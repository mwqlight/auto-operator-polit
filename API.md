# API 接口文档

## 概述

Auto Operator Polit 智能运维平台提供 RESTful API 接口，支持服务器管理、批量执行、智能监控等功能。所有接口遵循统一的响应格式，并使用 JWT 进行身份认证。

## 认证方式

所有 API 请求需要在请求头中携带 JWT Token：

```
Authorization: Bearer <your-jwt-token>
```

## 统一响应格式

所有 API 响应遵循统一格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 具体数据
  },
  "timestamp": 1650000000000
}
```

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或认证失败 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 10001 | 用户不存在 |
| 10002 | 密码错误 |
| 10003 | 服务器不存在 |

## 服务器管理 API

### 1. 获取服务器列表

**请求方式**: GET  
**请求路径**: /api/v1/servers  
**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页大小，默认10 |
| keyword | string | 否 | 搜索关键词 |
| groupId | long | 否 | 服务器分组ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "items": [
      {
        "id": 1,
        "name": "web-server-01",
        "ip": "192.168.1.100",
        "port": 22,
        "username": "root",
        "osType": "Linux",
        "osVersion": "CentOS 7.9",
        "status": "ONLINE",
        "cpuUsage": 45.2,
        "memoryUsage": 68.5,
        "diskUsage": 32.1,
        "groupId": 1,
        "groupName": "Web服务器",
        "tags": ["web", "nginx"],
        "createTime": "2024-01-01 10:00:00",
        "updateTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10,
    "totalPages": 1
  },
  "timestamp": 1650000000000
}
```

### 2. 获取服务器详情

**请求方式**: GET  
**请求路径**: /api/v1/servers/{id}  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 服务器ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "name": "web-server-01",
    "ip": "192.168.1.100",
    "port": 22,
    "username": "root",
    "password": "******",
    "privateKey": "******",
    "osType": "Linux",
    "osVersion": "CentOS 7.9",
    "kernelVersion": "3.10.0-1160.el7.x86_64",
    "status": "ONLINE",
    "cpuUsage": 45.2,
    "memoryUsage": 68.5,
    "diskUsage": 32.1,
    "networkIn": 1024.5,
    "networkOut": 2048.3,
    "uptime": 86400,
    "processCount": 156,
    "groupId": 1,
    "groupName": "Web服务器",
    "tags": ["web", "nginx"],
    "description": "Web服务器01",
    "creator": "admin",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-01 10:00:00"
  },
  "timestamp": 1650000000000
}
```

### 3. 创建服务器

**请求方式**: POST  
**请求路径**: /api/v1/servers  
**请求体**:
```json
{
  "name": "web-server-02",
  "ip": "192.168.1.101",
  "port": 22,
  "username": "root",
  "password": "password123",
  "osType": "Linux",
  "groupId": 1,
  "tags": ["web", "nginx"],
  "description": "Web服务器02",
  "creator": "admin"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 2,
    "name": "web-server-02",
    "ip": "192.168.1.101",
    "port": 22,
    "username": "root",
    "osType": "Linux",
    "status": "OFFLINE",
    "groupId": 1,
    "groupName": "Web服务器",
    "tags": ["web", "nginx"],
    "description": "Web服务器02",
    "creator": "admin",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-01 10:00:00"
  },
  "timestamp": 1650000000000
}
```

### 4. 更新服务器

**请求方式**: PUT  
**请求路径**: /api/v1/servers/{id}  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 服务器ID |

**请求体**:
```json
{
  "name": "web-server-02-updated",
  "ip": "192.168.1.101",
  "port": 22,
  "username": "root",
  "osType": "Linux",
  "groupId": 1,
  "tags": ["web", "nginx", "updated"],
  "description": "Web服务器02已更新"
}
```

### 5. 删除服务器

**请求方式**: DELETE  
**请求路径**: /api/v1/servers/{id}  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 服务器ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": 1650000000000
}
```

### 6. 测试服务器连接

**请求方式**: POST  
**请求路径**: /api/v1/servers/{id}/test-connection  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 服务器ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "连接成功",
  "data": {
    "connected": true,
    "responseTime": 125,
    "message": "连接成功"
  },
  "timestamp": 1650000000000
}
```

## 批量执行 API

### 1. 创建批量任务

**请求方式**: POST  
**请求路径**: /api/v1/batch/tasks  
**请求体**:
```json
{
  "name": "更新系统时间",
  "description": "同步所有服务器系统时间",
  "commandType": "COMMAND",
  "command": "ntpdate -s time.nist.gov",
  "script": "",
  "serverIds": [1, 2, 3],
  "executeType": "PARALLEL",
  "timeout": 300,
  "creator": "admin"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1,
    "name": "更新系统时间",
    "description": "同步所有服务器系统时间",
    "commandType": "COMMAND",
    "command": "ntpdate -s time.nist.gov",
    "script": "",
    "executeType": "PARALLEL",
    "timeout": 300,
    "status": "PENDING",
    "successCount": 0,
    "failureCount": 0,
    "totalCount": 3,
    "creator": "admin",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-01 10:00:00"
  },
  "timestamp": 1650000000000
}
```

### 2. 获取批量任务列表

**请求方式**: GET  
**请求路径**: /api/v1/batch/tasks  
**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页大小，默认10 |
| keyword | string | 否 | 搜索关键词 |
| status | string | 否 | 任务状态 |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "items": [
      {
        "id": 1,
        "name": "更新系统时间",
        "description": "同步所有服务器系统时间",
        "commandType": "COMMAND",
        "command": "ntpdate -s time.nist.gov",
        "executeType": "PARALLEL",
        "timeout": 300,
        "status": "RUNNING",
        "successCount": 1,
        "failureCount": 0,
        "totalCount": 3,
        "creator": "admin",
        "createTime": "2024-01-01 10:00:00",
        "updateTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10,
    "totalPages": 1
  },
  "timestamp": 1650000000000
}
```

### 3. 获取批量任务详情

**请求方式**: GET  
**请求路径**: /api/v1/batch/tasks/{id}  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 任务ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "name": "更新系统时间",
    "description": "同步所有服务器系统时间",
    "commandType": "COMMAND",
    "command": "ntpdate -s time.nist.gov",
    "script": "",
    "executeType": "PARALLEL",
    "timeout": 300,
    "status": "COMPLETED",
    "successCount": 3,
    "failureCount": 0,
    "totalCount": 3,
    "startTime": "2024-01-01 10:00:00",
    "endTime": "2024-01-01 10:01:30",
    "duration": 90,
    "creator": "admin",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-01 10:01:30"
  },
  "timestamp": 1650000000000
}
```

### 4. 获取批量任务执行记录

**请求方式**: GET  
**请求路径**: /api/v1/batch/tasks/{id}/records  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 任务ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页大小，默认10 |
| status | string | 否 | 执行状态 |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "items": [
      {
        "id": 1,
        "taskId": 1,
        "serverId": 1,
        "serverName": "web-server-01",
        "serverIp": "192.168.1.100",
        "command": "ntpdate -s time.nist.gov",
        "status": "SUCCESS",
        "exitCode": 0,
        "output": "成功同步时间",
        "error": "",
        "startTime": "2024-01-01 10:00:00",
        "endTime": "2024-01-01 10:00:30",
        "duration": 30
      }
    ],
    "total": 3,
    "page": 1,
    "size": 10,
    "totalPages": 1
  },
  "timestamp": 1650000000000
}
```

## 智能监控 API

### 1. 创建监控指标

**请求方式**: POST  
**请求路径**: /api/v1/monitoring/metrics  
**请求体**:
```json
{
  "name": "CPU使用率",
  "description": "服务器CPU使用率监控",
  "type": "PERCENTAGE",
  "unit": "%",
  "serverId": 1,
  "serviceId": null,
  "tags": ["system", "cpu"],
  "collectInterval": 60,
  "retentionDays": 30,
  "enabled": true,
  "creator": "admin"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1,
    "name": "CPU使用率",
    "description": "服务器CPU使用率监控",
    "type": "PERCENTAGE",
    "unit": "%",
    "serverId": 1,
    "serviceId": null,
    "tags": ["system", "cpu"],
    "collectInterval": 60,
    "retentionDays": 30,
    "enabled": true,
    "creator": "admin",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-01 10:00:00"
  },
  "timestamp": 1650000000000
}
```

### 2. 创建预警规则

**请求方式**: POST  
**请求路径**: /api/v1/monitoring/alert-rules  
**请求体**:
```json
{
  "name": "CPU使用率过高预警",
  "description": "当CPU使用率超过80%时触发预警",
  "metricName": "CPU使用率",
  "condition": "GREATER_THAN",
  "threshold": "80",
  "severity": "WARNING",
  "serverId": 1,
  "serviceId": null,
  "executeFrequency": "*/5 * * * *",
  "notificationConfig": "{\"email\":[\"admin@example.com\"],\"webhook\":[\"http://example.com/webhook\"]}",
  "enabled": true,
  "creator": "admin"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1,
    "name": "CPU使用率过高预警",
    "description": "当CPU使用率超过80%时触发预警",
    "metricName": "CPU使用率",
    "condition": "GREATER_THAN",
    "threshold": "80",
    "severity": "WARNING",
    "serverId": 1,
    "serviceId": null,
    "executeFrequency": "*/5 * * * *",
    "notificationConfig": "{\"email\":[\"admin@example.com\"],\"webhook\":[\"http://example.com/webhook\"]}",
    "enabled": true,
    "creator": "admin",
    "createTime": "2024-01-01 10:00:00",
    "updateTime": "2024-01-01 10:00:00"
  },
  "timestamp": 1650000000000
}
```

### 3. 获取预警记录列表

**请求方式**: GET  
**请求路径**: /api/v1/monitoring/alert-records  
**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页大小，默认10 |
| status | string | 否 | 预警状态 |
| ruleId | long | 否 | 规则ID |
| serverId | long | 否 | 服务器ID |
| serviceId | long | 否 | 服务ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "items": [
      {
        "id": 1,
        "ruleId": 1,
        "ruleName": "CPU使用率过高预警",
        "serverId": 1,
        "serviceId": null,
        "metricName": "CPU使用率",
        "currentValue": "85.2",
        "threshold": "80",
        "severity": "WARNING",
        "message": "CPU使用率超过阈值",
        "details": "当前CPU使用率为85.2%，超过阈值80%",
        "status": "ACTIVE",
        "notificationSent": true,
        "resolver": null,
        "resolveTime": null,
        "resolveRemark": null,
        "suppressor": null,
        "suppressTime": null,
        "suppressRemark": null,
        "suppressExpireTime": null,
        "creator": "system",
        "createTime": "2024-01-01 10:00:00",
        "updateTime": "2024-01-01 10:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10,
    "totalPages": 1
  },
  "timestamp": 1650000000000
}
```

### 4. 解决预警记录

**请求方式**: PUT  
**请求路径**: /api/v1/monitoring/alert-records/{id}/resolve  
**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 记录ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| resolver | string | 是 | 解决人 |
| resolveRemark | string | 否 | 解决备注 |

**响应示例**:
```json
{
  "code": 200,
  "message": "解决成功",
  "data": null,
  "timestamp": 1650000000000
}
```

## 自然语言助手 API

### 1. 发送自然语言请求

**请求方式**: POST  
**请求路径**: /api/v1/assistant/chat  
**请求体**:
```json
{
  "message": "查看web-server-01的CPU使用率",
  "sessionId": "session-123456"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "reply": "web-server-01的当前CPU使用率为45.2%，状态正常。",
    "actions": [
      {
        "type": "VIEW_METRIC",
        "description": "查看CPU使用率",
        "params": {
          "serverId": 1,
          "metricName": "CPU使用率"
        }
      }
    ],
    "sessionId": "session-123456"
  },
  "timestamp": 1650000000000
}
```

## 完整API文档

完整API文档可通过Swagger UI访问：http://localhost:8080/swagger-ui.html

## 错误处理

当API请求失败时，会返回相应的错误码和错误信息：

```json
{
  "code": 400,
  "message": "请求参数错误",
  "data": null,
  "timestamp": 1650000000000
}
```

常见错误码及处理方式：

1. **401 未认证**: 请检查请求头中的JWT Token是否正确
2. **403 权限不足**: 请检查当前用户是否有权限访问该资源
3. **404 资源不存在**: 请检查请求的资源ID是否正确
4. **500 服务器内部错误**: 请联系系统管理员

## 限流规则

为防止API滥用，系统实现了以下限流规则：

1. 每个用户每分钟最多请求100次
2. 每个IP每分钟最多请求200次
3. 批量操作接口每分钟最多请求10次

超过限流规则时，会返回429状态码：

```json
{
  "code": 429,
  "message": "请求过于频繁，请稍后再试",
  "data": null,
  "timestamp": 1650000000000
}
```