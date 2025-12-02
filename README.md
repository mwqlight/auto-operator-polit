# Auto Operator Polit 智能运维平台

## 项目简介

Auto Operator Polit 是一个基于 Spring Boot + Vue3 的前后端分离智能运维平台，集成了服务器管理、批量执行、智能监控、预警通知、自然语言助手等功能，旨在提供一站式运维解决方案。

## 技术栈

### 后端技术栈
- **框架**: Spring Boot 3.0+
- **数据库**: MySQL 8.0+
- **缓存**: Redis 6.0+
- **安全**: Spring Security + JWT
- **文档**: SpringDoc OpenAPI 3.0
- **构建工具**: Maven
- **JDK版本**: OpenJDK 17+

### 前端技术栈
- **框架**: Vue 3.3+
- **语言**: TypeScript 5.0+
- **UI组件**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios
- **构建工具**: Vite

## 项目结构

```
auto-operator-polit/
├── auto-operator-backend/          # 后端项目
│   ├── src/main/java/com/opolis/
│   │   ├── config/                 # 配置类
│   │   ├── controller/             # 控制层
│   │   ├── dto/                    # 数据传输对象
│   │   │   ├── request/            # 请求DTO
│   │   │   └── response/           # 响应DTO
│   │   ├── entity/                 # 实体类
│   │   ├── exception/              # 异常处理
│   │   ├── repository/             # 数据访问层
│   │   ├── service/                # 业务逻辑层
│   │   │   └── impl/               # 实现类
│   │   ├── task/                   # 定时任务
│   │   ├── util/                   # 工具类
│   │   └── Application.java        # 启动类
│   └── pom.xml                     # Maven配置
└── auto-operator-frontend/         # 前端项目
    ├── src/
    │   ├── api/                    # API接口封装
    │   ├── assets/                 # 静态资源
    │   ├── components/             # 公共组件
    │   ├── composables/            # 组合式API
    │   ├── router/                 # 路由配置
    │   ├── store/                  # 状态管理
    │   ├── styles/                 # 全局样式
    │   ├── types/                  # TypeScript类型定义
    │   ├── utils/                  # 工具函数
    │   ├── views/                  # 页面视图
    │   ├── App.vue                 # 根组件
    │   └── main.ts                 # 入口文件
    ├── package.json                # 依赖配置
    └── vite.config.ts              # Vite配置
```

## 核心功能模块

### 1. 服务器资源管理
- 服务器信息采集与展示
- 服务器分组管理
- 服务器状态监控
- 服务器详情查看

### 2. 批量执行引擎
- 批量命令执行
- 脚本分发与执行
- 执行结果收集与展示
- 执行历史记录

### 3. 服务器初始化与加固
- 操作系统安装配置
- 系统安全加固
- 基础软件安装
- 系统优化配置

### 4. 存储与RAID管理
- 磁盘分区管理
- RAID配置
- 文件系统管理
- 存储监控

### 5. 操作系统与服务部署
- 系统安装自动化
- 服务部署管理
- 配置管理
- 版本控制

### 6. 智能监控与预警
- 监控指标配置
- 预警规则设置
- 预警通知管理
- 监控仪表板

### 7. 自然语言运维助手
- 自然语言命令解析
- 智能运维建议
- 故障诊断
- 知识库查询

### 8. 驾驶舱UI
- 运维数据可视化
- 系统状态总览
- 关键指标展示
- 实时监控

## 快速开始

### 环境准备
1. JDK 17+
2. Node.js 18+
3. MySQL 8.0+
4. Redis 6.0+

### 后端启动
```bash
# 进入后端目录
cd auto-operator-backend

# 配置数据库连接
# 编辑 src/main/resources/application.yml

# 启动后端服务
mvn spring-boot:run
```

### 前端启动
```bash
# 进入前端目录
cd auto-operator-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 访问地址
- 前端地址: http://localhost:5173
- 后端API: http://localhost:8080
- API文档: http://localhost:8080/swagger-ui.html

## API文档

项目使用 SpringDoc OpenAPI 3.0 自动生成API文档，启动后端服务后，可通过以下地址访问：

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## 数据库设计

### 主要数据表
- `sys_server`: 服务器信息表
- `sys_server_group`: 服务器分组表
- `batch_task`: 批量任务表
- `batch_task_record`: 批量任务执行记录表
- `monitoring_metric`: 监控指标表
- `alert_rule`: 预警规则表
- `alert_record`: 预警记录表
- `monitoring_dashboard`: 监控仪表板表

## 开发规范

### 后端开发规范
1. 遵循RESTful API设计原则
2. 使用统一的响应格式
3. 使用DTO进行数据传输
4. 使用Service层处理业务逻辑
5. 使用Repository层进行数据访问
6. 使用全局异常处理
7. 使用Lombok简化代码
8. 使用Swagger注解生成API文档

### 前端开发规范
1. 使用TypeScript进行类型检查
2. 使用Vue3 Composition API
3. 使用Pinia进行状态管理
4. 使用Element Plus组件库
5. 使用Axios进行HTTP请求
6. 使用Vue Router进行路由管理
7. 遵循单一职责原则组织组件
8. 使用组合式API组织逻辑

## 部署说明

### Docker部署
```bash
# 构建后端镜像
cd auto-operator-backend
docker build -t auto-operator-backend .

# 构建前端镜像
cd auto-operator-frontend
docker build -t auto-operator-frontend .

# 使用docker-compose启动
docker-compose up -d
```

### 传统部署
1. 打包后端: `mvn clean package`
2. 打包前端: `npm run build`
3. 部署后端JAR包到服务器
4. 部署前端dist目录到Nginx

## 贡献指南

1. Fork 本仓库
2. 创建特性分支: `git checkout -b feature/xxx`
3. 提交代码: `git commit -am 'Add some feature'`
4. 推送分支: `git push origin feature/xxx`
5. 提交Pull Request

## 许可证

本项目采用 MIT 许可证，详情请参阅 [LICENSE](LICENSE) 文件。

## 联系方式

如有问题或建议，请通过以下方式联系：

- 邮箱: support@opolis.com
- 项目地址: https://github.com/opolis/auto-operator-polit

## 更新日志

### v1.0.0 (2024-01-01)
- 初始版本发布
- 实现基础服务器管理功能
- 实现批量执行功能
- 实现智能监控与预警功能
- 实现自然语言运维助手功能