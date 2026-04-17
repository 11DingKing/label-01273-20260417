# 部署说明文档

## 目录

1. [环境要求](#1-环境要求)
2. [开发环境搭建](#2-开发环境搭建)
3. [Docker 部署（推荐）](#3-docker-部署推荐)
4. [手动部署](#4-手动部署)
5. [生产环境配置](#5-生产环境配置)
6. [常见问题](#6-常见问题)

---

## 1. 环境要求

### 1.1 开发环境

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 17+ | 后端运行环境 |
| Node.js | 18+ | 前端构建工具 |
| Maven | 3.8+ | 后端依赖管理 |
| MySQL | 8.0+ | 数据库 |
| Redis | 7.0+ | 缓存服务 |
| Git | 2.30+ | 版本控制 |

### 1.2 生产环境

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| Docker | 20.10+ | 容器化部署 |
| Docker Compose | 2.0+ | 容器编排 |
| Nginx | 1.20+ | 反向代理（可选） |

---

## 2. 开发环境搭建

### 2.1 克隆项目

```bash
git clone <repository-url>
cd recruit-system
```

### 2.2 数据库初始化

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE recruit_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入数据
mysql -u root -p recruit_db < sql/schema.sql
```

### 2.3 Redis 启动

```bash
# macOS
brew services start redis

# Linux
sudo systemctl start redis

# Windows
redis-server
```

### 2.4 后端启动

```bash
cd backend

# 修改配置文件（如需要）
# vim src/main/resources/application.yml

# 编译打包
mvn clean package -DskipTests

# 启动服务
java -jar target/recruit-system-1.0.0.jar

# 或使用 Maven 直接运行
mvn spring-boot:run
```

**配置说明：**

```yaml
# application.yml 关键配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/recruit_db
    username: root
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379
```

### 2.5 前端启动

```bash
cd frontend-admin

# 安装依赖
npm install

# 开发模式启动
npm run dev

# 访问地址：http://localhost:5173
```

**代理配置：**

```javascript
// vite.config.js
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:9999',
        changeOrigin: true
      }
    }
  }
})
```

---

## 3. Docker 部署（推荐）

### 3.1 一键启动

```bash
# 构建并启动所有服务
docker-compose up --build -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v
```

### 3.2 服务说明

| 服务 | 端口 | 访问地址 |
|------|------|----------|
| 前端管理系统 | 8081 | http://localhost:8081 |
| 后端 API | 9999 | http://localhost:9999/api |
| API 文档 | 9999 | http://localhost:9999/api/doc.html |
| MySQL | 3307 | localhost:3307 |
| Redis | 6379 | localhost:6379 |

### 3.3 环境变量配置

```yaml
# docker-compose.yml 中的环境变量
environment:
  - MYSQL_HOST=mysql
  - MYSQL_PORT=3306
  - MYSQL_DB=recruit_db
  - MYSQL_USER=root
  - MYSQL_PASSWORD=root123456
  - REDIS_HOST=redis
  - REDIS_PORT=6379
  - JWT_SECRET=your-jwt-secret-key
```

### 3.4 数据持久化

数据卷配置：
- `mysql_data`: MySQL 数据文件
- `redis_data`: Redis 数据文件

```bash
# 查看数据卷
docker volume ls

# 备份 MySQL 数据
docker exec recruit-mysql mysqldump -uroot -proot123456 recruit_db > backup.sql

# 恢复 MySQL 数据
docker exec -i recruit-mysql mysql -uroot -proot123456 recruit_db < backup.sql
```

---

## 4. 手动部署

### 4.1 后端部署

#### 4.1.1 构建 JAR 包

```bash
cd backend
mvn clean package -DskipTests -Pprod
```

#### 4.1.2 服务器部署

```bash
# 上传 JAR 包到服务器
scp target/recruit-system-1.0.0.jar user@server:/opt/recruit/

# SSH 连接服务器
ssh user@server

# 创建配置文件
cat > /opt/recruit/application-prod.yml << EOF
spring:
  datasource:
    url: jdbc:mysql://db-server:3306/recruit_db
    username: recruit_user
    password: secure_password
  data:
    redis:
      host: redis-server
      port: 6379
      password: redis_password
jwt:
  secret: your-production-jwt-secret
EOF

# 启动服务
nohup java -jar recruit-system-1.0.0.jar --spring.profiles.active=prod > /opt/recruit/logs/app.log 2>&1 &

# 使用 systemd 管理（推荐）
# 见下方 systemd 配置
```

#### 4.1.3 Systemd 服务配置

```ini
# /etc/systemd/system/recruit.service
[Unit]
Description=Recruit System Backend
After=network.target mysql.service redis.service

[Service]
Type=simple
User=recruit
ExecStart=/usr/bin/java -jar /opt/recruit/recruit-system-1.0.0.jar --spring.profiles.active=prod
WorkingDirectory=/opt/recruit
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
# 启用并启动服务
sudo systemctl daemon-reload
sudo systemctl enable recruit
sudo systemctl start recruit
sudo systemctl status recruit
```

### 4.2 前端部署

#### 4.2.1 构建生产包

```bash
cd frontend-admin

# 修改生产环境 API 地址
# .env.production
# VITE_API_BASE_URL=/api

# 构建
npm run build
```

#### 4.2.2 Nginx 配置

```nginx
# /etc/nginx/conf.d/recruit.conf
server {
    listen 80;
    server_name recruit.example.com;
    
    # 前端静态文件
    root /var/www/recruit;
    index index.html;
    
    # 启用 gzip
    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml;
    gzip_min_length 1000;
    
    # 前端路由
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # 后端 API 代理
    location /api {
        proxy_pass http://127.0.0.1:9999;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket 支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 超时配置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
    
    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

```bash
# 部署前端文件
scp -r dist/* user@server:/var/www/recruit/

# 重新加载 Nginx
sudo nginx -t
sudo systemctl reload nginx
```

---

## 5. 生产环境配置

### 5.1 安全配置

#### 5.1.1 JWT 密钥

```yaml
jwt:
  secret: ${JWT_SECRET}  # 使用环境变量，不要硬编码
  expiration: 86400000   # Token 有效期 24 小时
```

#### 5.1.2 数据库安全

```sql
-- 创建专用数据库用户
CREATE USER 'recruit_user'@'%' IDENTIFIED BY 'secure_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON recruit_db.* TO 'recruit_user'@'%';
FLUSH PRIVILEGES;
```

#### 5.1.3 Redis 安全

```conf
# redis.conf
requirepass your_redis_password
bind 127.0.0.1
```

### 5.2 性能优化

#### 5.2.1 JVM 参数

```bash
java -Xms512m -Xmx1024m -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar recruit-system-1.0.0.jar
```

#### 5.2.2 数据库连接池

```yaml
spring:
  datasource:
    hikari:
      minimum-idle: 10
      maximum-pool-size: 50
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### 5.3 日志配置

```yaml
logging:
  level:
    com.recruit: info
    org.springframework: warn
  file:
    name: /var/log/recruit/app.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30
```

### 5.4 监控配置

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when_authorized
```

---

## 6. 常见问题

### 6.1 数据库连接失败

**问题**: `Communications link failure`

**解决方案**:
1. 检查 MySQL 服务是否启动
2. 检查数据库连接参数
3. 检查防火墙规则

```bash
# 检查 MySQL 状态
systemctl status mysql

# 测试连接
mysql -h localhost -u root -p
```

### 6.2 Redis 连接失败

**问题**: `Unable to connect to Redis`

**解决方案**:
1. 检查 Redis 服务状态
2. 检查密码配置
3. 检查端口是否被占用

```bash
# 检查 Redis 状态
redis-cli ping

# 查看端口占用
netstat -tlnp | grep 6379
```

### 6.3 前端无法访问后端 API

**问题**: 跨域错误或 404

**解决方案**:
1. 检查 Nginx 代理配置
2. 检查后端服务是否正常运行
3. 检查 API 路径是否正确

```bash
# 测试后端 API
curl http://localhost:9999/api/auth/captcha
```

### 6.4 Docker 启动失败

**问题**: 容器无法启动

**解决方案**:
```bash
# 查看容器日志
docker-compose logs <service-name>

# 检查端口占用
netstat -tlnp | grep <port>

# 重新构建
docker-compose down
docker-compose up --build -d
```

### 6.5 内存不足

**问题**: OutOfMemoryError

**解决方案**:
1. 增加 JVM 堆内存
2. 检查是否有内存泄漏
3. 优化代码和查询

```bash
# 增加内存
java -Xms512m -Xmx2g -jar recruit-system-1.0.0.jar
```

---

## 附录

### A. 端口清单

| 服务 | 端口 | 协议 |
|------|------|------|
| 前端（开发） | 5173 | HTTP |
| 前端（生产） | 8081 | HTTP |
| 后端 API | 9999 | HTTP |
| MySQL | 3306/3307 | TCP |
| Redis | 6379 | TCP |

### B. 健康检查

```bash
# 后端健康检查
curl http://localhost:9999/api/actuator/health

# MySQL 健康检查
mysqladmin -u root -p ping

# Redis 健康检查
redis-cli ping
```

### C. 日志位置

| 服务 | 日志位置 |
|------|----------|
| 后端 | `/opt/recruit/logs/` 或 Docker logs |
| Nginx | `/var/log/nginx/` |
| MySQL | `/var/log/mysql/` |
| Redis | `/var/log/redis/` |
