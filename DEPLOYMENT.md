# 部署文档

## 概述

本文档详细介绍了 Auto Operator Polit 智能运维平台的部署方案，包括开发环境、测试环境和生产环境的部署步骤。

## 系统要求

### 硬件要求

| 环境 | CPU | 内存 | 硬盘 | 网络 |
|------|-----|------|------|------|
| 开发环境 | 2核 | 4GB | 50GB | 100Mbps |
| 测试环境 | 4核 | 8GB | 100GB | 1Gbps |
| 生产环境 | 8核 | 16GB | 500GB | 1Gbps |

### 软件要求

| 软件 | 版本 | 说明 |
|------|------|------|
| 操作系统 | CentOS 7+ / Ubuntu 18.04+ | Linux系统 |
| JDK | 11+ | Java开发环境 |
| Maven | 3.6+ | 项目构建工具 |
| Node.js | 16+ | 前端运行环境 |
| MySQL | 8.0+ | 数据库 |
| Redis | 6.0+ | 缓存 |
| Nginx | 1.18+ | 反向代理 |
| Docker | 20.10+ | 容器化部署（可选） |

## 部署架构

```
                    ┌─────────────┐
                    │   用户       │
                    └─────┬───────┘
                          │
                    ┌─────▼───────┐
                    │   Nginx     │
                    │  (反向代理)   │
                    └─────┬───────┘
                          │
          ┌───────────────┼───────────────┐
          │               │               │
    ┌─────▼─────┐  ┌─────▼─────┐  ┌─────▼─────┐
    │  前端服务   │  │  后端服务   │  │  文件服务   │
    │ (Vue3)     │  │(SpringBoot)│  │ (MinIO)    │
    └─────┬─────┘  └─────┬─────┘  └─────┬─────┘
          │               │               │
          └───────────────┼───────────────┘
                          │
          ┌───────────────┼───────────────┐
          │               │               │
    ┌─────▼─────┐  ┌─────▼─────┐  ┌─────▼─────┐
    │   MySQL   │  │   Redis   │  │  其他服务   │
    │  (数据库)  │  │  (缓存)   │  │ (监控/日志) │
    └───────────┘  └───────────┘  └───────────┘
```

## 部署步骤

### 1. 环境准备

#### 1.1 安装基础软件

```bash
# CentOS/RHEL
sudo yum update -y
sudo yum install -y wget curl git vim

# Ubuntu/Debian
sudo apt-get update -y
sudo apt-get install -y wget curl git vim
```

#### 1.2 安装JDK 11

```bash
# 下载并安装JDK 11
wget https://download.java.net/java/GA/jdk11/9/GPL/openjdk-11.0.2_linux-x64_bin.tar.gz
tar -xzf openjdk-11.0.2_linux-x64_bin.tar.gz
sudo mv jdk-11.0.2 /usr/local/java

# 配置环境变量
echo 'export JAVA_HOME=/usr/local/java' >> ~/.bashrc
echo 'export PATH=$PATH:$JAVA_HOME/bin' >> ~/.bashrc
source ~/.bashrc

# 验证安装
java -version
```

#### 1.3 安装Maven

```bash
# 下载并安装Maven
wget https://archive.apache.org/dist/maven/maven-3/3.8.6/binaries/apache-maven-3.8.6-bin.tar.gz
tar -xzf apache-maven-3.8.6-bin.tar.gz
sudo mv apache-maven-3.8.6 /usr/local/maven

# 配置环境变量
echo 'export MAVEN_HOME=/usr/local/maven' >> ~/.bashrc
echo 'export PATH=$PATH:$MAVEN_HOME/bin' >> ~/.bashrc
source ~/.bashrc

# 验证安装
mvn -version
```

#### 1.4 安装Node.js

```bash
# 使用nvm安装Node.js
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.0/install.sh | bash
source ~/.bashrc
nvm install 16
nvm use 16

# 验证安装
node -v
npm -v
```

#### 1.5 安装MySQL

```bash
# CentOS/RHEL 8
sudo dnf install -y @mysql:8.0
sudo systemctl start mysqld
sudo systemctl enable mysqld

# Ubuntu/Debian
sudo apt-get update -y
sudo apt-get install -y mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql

# 安全配置
sudo mysql_secure_installation

# 创建数据库和用户
mysql -u root -p
```

```sql
-- 创建数据库
CREATE DATABASE auto_operator_polit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户
CREATE USER 'opolis'@'%' IDENTIFIED BY 'StrongPassword123!';
GRANT ALL PRIVILEGES ON auto_operator_polit.* TO 'opolis'@'%';
FLUSH PRIVILEGES;
```

#### 1.6 安装Redis

```bash
# CentOS/RHEL
sudo yum install -y redis
sudo systemctl start redis
sudo systemctl enable redis

# Ubuntu/Debian
sudo apt-get update -y
sudo apt-get install -y redis-server
sudo systemctl start redis-server
sudo systemctl enable redis-server

# 验证安装
redis-cli ping
```

#### 1.7 安装Nginx

```bash
# CentOS/RHEL
sudo yum install -y nginx
sudo systemctl start nginx
sudo systemctl enable nginx

# Ubuntu/Debian
sudo apt-get update -y
sudo apt-get install -y nginx
sudo systemctl start nginx
sudo systemctl enable nginx

# 验证安装
nginx -v
```

### 2. 部署后端服务

#### 2.1 获取源码

```bash
# 克隆项目
git clone https://github.com/your-org/auto-operator-polit.git
cd auto-operator-polit/auto-operator-backend
```

#### 2.2 修改配置文件

```bash
# 复制配置文件模板
cp src/main/resources/application.yml.example src/main/resources/application.yml

# 编辑配置文件
vim src/main/resources/application.yml
```

配置文件示例：

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  application:
    name: auto-operator-backend
  datasource:
    url: jdbc:mysql://localhost:3306/auto_operator_polit?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: opolis
    password: StrongPassword123!
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
    timeout: 3000
    lettuce:
      pool:
        max-active: 8
        max-wait: -1
        max-idle: 8
        min-idle: 0
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true

# JWT配置
jwt:
  secret: your-secret-key
  expiration: 86400000 # 24小时

# 文件上传配置
file:
  upload:
    path: /data/uploads
    max-size: 10MB

# 邮件配置
mail:
  host: smtp.example.com
  port: 587
  username: your-email@example.com
  password: your-email-password
  from: your-email@example.com

# 其他配置
logging:
  level:
    com.opolis: DEBUG
    org.springframework.security: DEBUG
  file:
    name: /data/logs/auto-operator-backend.log
```

#### 2.3 构建项目

```bash
# 构建项目
mvn clean package -DskipTests

# 构建完成后，会在target目录下生成jar文件
ls -la target/*.jar
```

#### 2.4 启动服务

```bash
# 创建日志目录
sudo mkdir -p /data/logs
sudo chown $USER:$USER /data/logs

# 启动服务
java -jar target/auto-operator-backend-1.0.0.jar

# 或者使用nohup后台运行
nohup java -jar target/auto-operator-backend-1.0.0.jar > /data/logs/startup.log 2>&1 &
```

#### 2.5 验证服务

```bash
# 检查服务是否启动
curl http://localhost:8080/api/actuator/health

# 检查日志
tail -f /data/logs/auto-operator-backend.log
```

### 3. 部署前端服务

#### 3.1 获取源码

```bash
# 进入前端目录
cd ../auto-operator-frontend
```

#### 3.2 修改配置文件

```bash
# 复制环境配置文件
cp .env.example .env.production

# 编辑环境配置文件
vim .env.production
```

环境配置文件示例：

```bash
# API地址
VITE_API_BASE_URL=http://your-domain.com/api

# 应用标题
VITE_APP_TITLE=Auto Operator Polit

# 其他配置
VITE_APP_VERSION=1.0.0
```

#### 3.3 安装依赖

```bash
# 安装依赖
npm install

# 或者使用yarn
yarn install
```

#### 3.4 构建项目

```bash
# 构建生产版本
npm run build

# 或者使用yarn
yarn build
```

#### 3.5 部署到Nginx

```bash
# 创建nginx目录
sudo mkdir -p /var/www/auto-operator-polit

# 复制构建文件
sudo cp -r dist/* /var/www/auto-operator-polit/

# 设置权限
sudo chown -R nginx:nginx /var/www/auto-operator-polit
# 或者Ubuntu/Debian
# sudo chown -R www-data:www-data /var/www/auto-operator-polit
```

#### 3.6 配置Nginx

```bash
# 创建nginx配置文件
sudo vim /etc/nginx/conf.d/auto-operator-polit.conf
```

Nginx配置示例：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 前端静态文件
    location / {
        root /var/www/auto-operator-polit;
        index index.html;
        try_files $uri $uri/ /index.html;
    }
    
    # API代理
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # WebSocket代理（如果需要）
    location /ws {
        proxy_pass http://localhost:8080;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        root /var/www/auto-operator-polit;
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

#### 3.7 重启Nginx

```bash
# 测试nginx配置
sudo nginx -t

# 重启nginx
sudo systemctl restart nginx
```

#### 3.8 验证前端服务

```bash
# 访问网站
curl http://your-domain.com

# 检查nginx日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

### 4. 配置SSL证书（可选）

#### 4.1 使用Let's Encrypt免费证书

```bash
# 安装certbot
sudo yum install -y certbot python3-certbot-nginx
# 或者Ubuntu/Debian
# sudo apt-get install -y certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d your-domain.com

# 设置自动续期
sudo crontab -e
# 添加以下行
0 12 * * * /usr/bin/certbot renew --quiet
```

#### 4.2 更新Nginx配置

证书获取后，Nginx配置会自动更新为HTTPS配置。

### 5. 配置防火墙

```bash
# CentOS/RHEL
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --permanent --add-port=22/tcp
sudo firewall-cmd --reload

# Ubuntu/Debian
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw enable
```

## Docker部署（可选）

### 1. 构建后端Docker镜像

```bash
# 进入后端目录
cd auto-operator-backend

# 创建Dockerfile
vim Dockerfile
```

Dockerfile示例：

```dockerfile
FROM openjdk:11-jre-slim

WORKDIR /app

COPY target/auto-operator-backend-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# 构建镜像
docker build -t auto-operator-backend:1.0.0 .

# 运行容器
docker run -d \
  --name auto-operator-backend \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/auto_operator_polit \
  -e SPRING_DATASOURCE_USERNAME=opolis \
  -e SPRING_DATASOURCE_PASSWORD=StrongPassword123! \
  -e SPRING_REDIS_HOST=redis \
  -v /data/logs:/app/logs \
  auto-operator-backend:1.0.0
```

### 2. 构建前端Docker镜像

```bash
# 进入前端目录
cd ../auto-operator-frontend

# 创建Dockerfile
vim Dockerfile
```

Dockerfile示例：

```dockerfile
# 构建阶段
FROM node:16-alpine as build-stage

WORKDIR /app

COPY package*.json ./
RUN npm install

COPY . .
RUN npm run build

# 生产阶段
FROM nginx:alpine as production-stage

COPY --from=build-stage /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

```bash
# 构建镜像
docker build -t auto-operator-frontend:1.0.0 .

# 运行容器
docker run -d \
  --name auto-operator-frontend \
  -p 80:80 \
  auto-operator-frontend:1.0.0
```

### 3. 使用Docker Compose

```bash
# 创建docker-compose.yml文件
vim docker-compose.yml
```

docker-compose.yml示例：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: auto-operator-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: auto_operator_polit
      MYSQL_USER: opolis
      MYSQL_PASSWORD: StrongPassword123!
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    command: --default-authentication-plugin=mysql_native_password

  redis:
    image: redis:6.2-alpine
    container_name: auto-operator-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

  backend:
    image: auto-operator-backend:1.0.0
    container_name: auto-operator-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/auto_operator_polit
      SPRING_DATASOURCE_USERNAME: opolis
      SPRING_DATASOURCE_PASSWORD: StrongPassword123!
      SPRING_REDIS_HOST: redis
    volumes:
      - /data/logs:/app/logs
    depends_on:
      - mysql
      - redis

  frontend:
    image: auto-operator-frontend:1.0.0
    container_name: auto-operator-frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
  redis_data:
```

```bash
# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f backend
```

## 监控与日志

### 1. 应用监控

#### 1.1 Spring Boot Actuator

后端已集成Spring Boot Actuator，提供以下端点：

- `/actuator/health` - 健康检查
- `/actuator/metrics` - 应用指标
- `/actuator/info` - 应用信息
- `/actuator/loggers` - 日志管理

#### 1.2 Prometheus监控

```yaml
# 在application.yml中添加Prometheus配置
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

### 2. 日志管理

#### 2.1 日志配置

```yaml
# 在application.yml中配置日志
logging:
  level:
    com.opolis: INFO
    org.springframework.security: WARN
    org.hibernate.SQL: WARN
  file:
    name: /data/logs/auto-operator-backend.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
    console: "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
```

#### 2.2 日志轮转

```bash
# 创建logrotate配置
sudo vim /etc/logrotate.d/auto-operator-backend
```

logrotate配置示例：

```
/data/logs/auto-operator-backend.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 root root
    postrotate
        systemctl reload auto-operator-backend
    endscript
}
```

## 备份与恢复

### 1. 数据库备份

```bash
# 创建备份脚本
vim /usr/local/bin/backup-mysql.sh
```

备份脚本示例：

```bash
#!/bin/bash

# 配置
DB_NAME="auto_operator_polit"
DB_USER="opolis"
DB_PASS="StrongPassword123!"
BACKUP_DIR="/data/backups/mysql"
DATE=$(date +%Y%m%d_%H%M%S)

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
mysqldump -u$DB_USER -p$DB_PASS $DB_NAME | gzip > $BACKUP_DIR/$DB_NAME_$DATE.sql.gz

# 删除7天前的备份
find $BACKUP_DIR -name "*.sql.gz" -mtime +7 -delete

echo "Backup completed: $BACKUP_DIR/$DB_NAME_$DATE.sql.gz"
```

```bash
# 设置执行权限
chmod +x /usr/local/bin/backup-mysql.sh

# 添加到crontab
crontab -e
# 添加以下行，每天凌晨2点执行备份
0 2 * * * /usr/local/bin/backup-mysql.sh
```

### 2. 数据库恢复

```bash
# 解压备份文件
gunzip < /data/backups/mysql/auto_operator_polit_20240101_020000.sql.gz | mysql -u opolis -p auto_operator_polit
```

## 性能优化

### 1. JVM参数优化

```bash
# 修改启动脚本
vim start.sh
```

启动脚本示例：

```bash
#!/bin/bash

# JVM参数
JAVA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/data/logs/"

# 启动应用
java $JAVA_OPTS -jar target/auto-operator-backend-1.0.0.jar
```

### 2. 数据库优化

```sql
-- MySQL配置优化
SET GLOBAL innodb_buffer_pool_size = 1073741824; -- 1GB
SET GLOBAL innodb_log_file_size = 268435456; -- 256MB
SET GLOBAL innodb_flush_log_at_trx_commit = 2;
SET GLOBAL sync_binlog = 0;
SET GLOBAL innodb_flush_method = O_DIRECT;
```

### 3. Nginx优化

```nginx
# 在nginx.conf中添加优化配置
worker_processes auto;
worker_connections 2048;

http {
    # 开启gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;
    
    # 缓存配置
    proxy_cache_path /var/cache/nginx levels=1:2 keys_zone=my_cache:10m max_size=10g inactive=60m use_temp_path=off;
    
    # 连接保持
    keepalive_timeout 65;
    keepalive_requests 100;
    
    # 其他优化...
}
```

## 故障排查

### 1. 常见问题

#### 1.1 服务无法启动

```bash
# 检查端口占用
netstat -tlnp | grep 8080

# 检查日志
tail -f /data/logs/auto-operator-backend.log

# 检查Java进程
ps -ef | grep java
```

#### 1.2 数据库连接失败

```bash
# 检查MySQL服务状态
systemctl status mysql

# 测试数据库连接
mysql -h localhost -u opolis -p auto_operator_polit

# 检查防火墙
firewall-cmd --list-all
```

#### 1.3 前端页面无法访问

```bash
# 检查Nginx服务状态
systemctl status nginx

# 检查Nginx配置
nginx -t

# 检查Nginx日志
tail -f /var/log/nginx/error.log
```

### 2. 性能问题排查

```bash
# 查看系统资源使用
top
htop
iostat
free -h

# 查看Java进程状态
jstat -gc <pid>
jstack <pid>
jmap -histo <pid>
```

## 安全加固

### 1. 系统安全

```bash
# 更新系统
sudo yum update -y

# 禁用不必要的服务
sudo systemctl disable bluetooth
sudo systemctl stop bluetooth

# 配置SSH安全
sudo vim /etc/ssh/sshd_config
# 修改以下配置
Port 2222
PermitRootLogin no
PasswordAuthentication no
PubkeyAuthentication yes

# 重启SSH服务
sudo systemctl restart sshd
```

### 2. 应用安全

```yaml
# 在application.yml中配置安全
spring:
  security:
    headers:
      frame-options: DENY
      content-type-options: true
      xss-protection: true
```

### 3. 数据库安全

```sql
-- 删除测试数据库
DROP DATABASE IF EXISTS test;

-- 删除匿名用户
DELETE FROM mysql.user WHERE User='';

-- 限制远程访问
UPDATE mysql.user SET Host='localhost' WHERE User='root';

-- 刷新权限
FLUSH PRIVILEGES;
```

## 升级指南

### 1. 后端升级

```bash
# 停止服务
sudo systemctl stop auto-operator-backend

# 备份当前版本
cp -r /opt/auto-operator-backend /opt/auto-operator-backend.bak

# 部署新版本
# ... (参考部署步骤)

# 启动服务
sudo systemctl start auto-operator-backend

# 验证升级
curl http://localhost:8080/api/actuator/info
```

### 2. 前端升级

```bash
# 备份当前版本
cp -r /var/www/auto-operator-polit /var/www/auto-operator-polit.bak

# 部署新版本
# ... (参考部署步骤)

# 重启Nginx
sudo systemctl reload nginx

# 验证升级
curl -I http://your-domain.com
```

### 3. 数据库升级

```bash
# 备份数据库
mysqldump -u opolis -p auto_operator_polit > backup_before_upgrade.sql

# 执行升级脚本
mysql -u opolis -p auto_operator_polit < upgrade_script.sql

# 验证升级
mysql -u opolis -p -e "SELECT version FROM schema_version;"
```

## 运维手册

### 1. 日常运维

#### 1.1 服务检查

```bash
# 检查服务状态
systemctl status auto-operator-backend
systemctl status nginx
systemctl status mysql
systemctl status redis

# 检查端口
netstat -tlnp | grep -E ':(80|443|8080|3306|6379)'

# 检查磁盘空间
df -h

# 检查内存使用
free -h
```

#### 1.2 日志检查

```bash
# 检查应用日志
tail -f /data/logs/auto-operator-backend.log

# 检查Nginx日志
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log

# 检查系统日志
journalctl -u auto-operator-backend -f
```

#### 1.3 性能监控

```bash
# 查看系统负载
uptime
top
htop

# 查看网络连接
ss -tuln

# 查看磁盘IO
iotop
```

### 2. 故障处理

#### 2.1 服务宕机

```bash
# 重启服务
systemctl restart auto-operator-backend
systemctl restart nginx

# 检查原因
journalctl -u auto-operator-backend --since "1 hour ago"
```

#### 2.2 数据库故障

```bash
# 检查MySQL状态
systemctl status mysql

# 修复数据库
mysqlcheck -u root -p --auto-repair --check --optimize auto_operator_polit

# 恢复备份
mysql -u opolis -p auto_operator_polit < backup.sql
```

#### 2.3 磁盘空间不足

```bash
# 查找大文件
find / -type f -size +1G -exec ls -lh {} \;

# 清理日志
find /data/logs -name "*.log" -mtime +7 -delete

# 清理Docker镜像和容器
docker system prune -a
```

## 总结

本文档详细介绍了 Auto Operator Polit 智能运维平台的部署方案，包括环境准备、服务部署、监控、备份、优化和运维等方面。在实际部署过程中，请根据实际环境和需求进行调整。

如有问题，请参考以下资源：

- 官方文档：https://docs.auto-operator-polit.com
- 问题反馈：https://github.com/your-org/auto-operator-polit/issues
- 技术支持：support@auto-operator-polit.com