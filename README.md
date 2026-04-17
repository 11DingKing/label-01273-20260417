# 企业级招聘系统

基于 Spring Boot + Vue 3 + MySQL 的企业级招聘管理系统，采用若依框架开发规范。

## How to Run

### Docker 一键启动（推荐）

```bash
# 克隆项目后进入目录
cd recruit-system

# 启动所有服务
docker-compose up --build -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 本地开发启动

**后端启动：**
```bash
cd backend

# 安装依赖并打包
mvn clean package -DskipTests

# 启动（确保MySQL和Redis已启动）
java -jar target/recruit-system-1.0.0.jar
```

**前端启动：**
```bash
cd frontend-admin

# 安装依赖
npm install

# 开发模式启动
npm run dev
```

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| 前端管理系统 | 8081 | http://localhost:8081 |
| 后端API | 9999 | http://localhost:9999/api |
| MySQL | 3307 | 数据库（映射端口3307） |
| Redis | 6379 | 缓存服务 |
| API文档 | 9999 | http://localhost:9999/api/doc.html |

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员，拥有全部权限 |
| 企业HR | hr001 | admin123 | 科技创新公司HR（有职位、投递、面试数据） |
| 企业HR | hr002 | admin123 | 字节跳动HR |
| 企业HR | hr003 | admin123 | 阿里巴巴HR |
| 求职者 | seeker001 | admin123 | 李明，Java开发（有投递和面试记录） |
| 求职者 | seeker002 | admin123 | 张伟，产品经理 |
| 求职者 | seeker003 | admin123 | 陈雪，UI设计师 |
| 求职者 | seeker004 | admin123 | 王小明，前端开发 |
| 求职者 | seeker005 | admin123 | 赵丽，数据分析师 |
| 求职者 | seeker006 | admin123 | 孙鹏，架构师（已收到Offer） |

### 测试数据说明

系统已预置丰富的测试数据，包括：

**招聘业务数据：**
- **3家企业**：科技创新公司、字节跳动、阿里巴巴
- **10个职位**：涵盖Java、前端、产品、设计、数据分析等岗位
- **6份简历**：完整的求职者简历数据
- **12条投递记录**：包含各种状态（待处理、通过、面试中、已录用、不合适）
- **8场面试**：包含待确认、已确认、已完成等状态
- **3条面试反馈**：详细的面试评价数据
- **10条消息通知**：系统消息、面试邀请、状态变更通知等

**管理平台数据：**
- **25条操作日志**：用户登录、职位发布、简历投递、面试安排、状态变更等操作记录
- **3个角色**：超级管理员、企业HR、求职者
- **11个菜单**：系统管理、招聘管理、数据统计等完整菜单树

## 题目内容

基于若依(RuoYi)框架开发一个功能完整、架构合理的企业级招聘系统，采用Spring Boot+Vue+MySQL技术栈进行构建。

### 核心功能模块

1. **用户管理模块**
   - 支持求职者、企业HR、系统管理员三种角色
   - 用户注册、登录、信息维护、权限分配
   - JWT Token认证

2. **职位发布与管理模块**
   - 职位发布、编辑、上下架、搜索
   - 职位分类、标签、薪资范围设置
   - 浏览量、投递量统计

3. **简历投递与筛选模块**
   - 简历创建、编辑、投递
   - 简历筛选、收藏、状态标记
   - 关键词搜索与多条件筛选

4. **面试流程管理模块**
   - 面试邀请、日程安排
   - 面试反馈、录用管理
   - 状态流转追踪

5. **消息通知系统**
   - 站内消息通知
   - 投递状态变更通知
   - 面试邀请通知

6. **数据统计分析模块**
   - 招聘数据可视化
   - 职位曝光率、投递量、转化率分析

### 技术架构

**后端技术栈：**
- Java 17 + Spring Boot 3.2
- Spring Security + JWT
- MyBatis-Plus
- MySQL 8.0 + Redis

**前端技术栈：**
- Vue 3 + Vite
- Element Plus
- Pinia + Vue Router
- Axios + ECharts

### 项目结构

```
├── backend/                  # 后端项目
│   ├── src/main/java/
│   │   └── com/recruit/
│   │       ├── common/       # 公共模块
│   │       ├── framework/    # 框架配置
│   │       └── project/      # 业务模块
│   │           ├── system/   # 系统管理
│   │           └── recruit/  # 招聘业务
│   └── src/main/resources/
│       ├── application.yml
│       └── mapper/
├── frontend-admin/           # 前端项目
│   ├── src/
│   │   ├── api/              # API接口
│   │   ├── components/       # 公共组件
│   │   ├── layout/           # 布局组件
│   │   ├── router/           # 路由配置
│   │   ├── store/            # 状态管理
│   │   ├── styles/           # 样式文件
│   │   └── views/            # 页面视图
│   └── vite.config.js
├── sql/                      # SQL脚本
├── docs/                     # 文档
├── docker-compose.yml
└── README.md
```

### 安全机制

- Spring Security 权限控制
- JWT Token 认证
- 密码 BCrypt 加密
- 全局异常处理
- 操作日志记录（AOP）
- 参数校验（@Valid）

### API接口

详细接口文档请查看：
- Knife4j文档：http://localhost:9999/api/doc.html
- 设计文档：[docs/project_design.md](docs/project_design.md)
- API接口文档：[docs/api.md](docs/api.md)

## 文档说明

| 文档 | 路径 | 说明 |
|------|------|------|
| 项目设计文档 | [docs/project_design.md](docs/project_design.md) | 系统架构、ER图、接口清单、UI规范 |
| API接口文档 | [docs/api.md](docs/api.md) | 详细的API接口说明，包含请求/响应示例 |
| 部署说明文档 | [docs/deployment.md](docs/deployment.md) | 开发环境搭建、Docker部署、生产环境配置 |
| 响应式设计文档 | [docs/responsive-design.md](docs/responsive-design.md) | 响应式设计规范和最佳实践 |

## 前端公共组件

系统提供了一套完整的公共组件库，位于 `frontend-admin/src/components/`：

### 通用组件 (common)
- `PageHeader` - 页面标题头部组件
- `SearchForm` - 通用搜索表单组件
- `DataTable` - 数据表格组件（支持分页、排序、选择）
- `ConfirmDialog` - 确认对话框组件

### 业务组件 (business)
- `StatCard` - 统计卡片组件
- `JobCard` - 职位卡片组件
- `ApplicationCard` - 投递记录卡片组件

## 测试

### 后端测试
```bash
cd backend
mvn test
```

### 前端测试
```bash
cd frontend-admin
npm run test           # 运行测试
npm run test:ui        # 测试UI界面
npm run test:coverage  # 测试覆盖率
```

## 数据备份

项目提供了数据备份脚本，位于 `scripts/backup.sh`：

```bash
# 全量备份
./scripts/backup.sh full

# 仅备份数据库
./scripts/backup.sh db

# 恢复数据
./scripts/backup.sh restore /path/to/backup.sql.gz
```

## 安全特性

- Spring Security 权限控制
- JWT Token 认证
- 密码 BCrypt 加密
- XSS 攻击防护
- SQL 注入防护（MyBatis-Plus 参数化查询）
- 全局异常处理
- 操作日志记录（AOP）
- 接口限流
- 参数校验（@Valid）

## 性能优化

- Redis 缓存（热点数据、Token、验证码）
- 异步处理（邮件发送）
- 数据库连接池（HikariCP）
- 前端组件懒加载
- 图片懒加载
- Gzip 压缩

## 许可证

MIT License
