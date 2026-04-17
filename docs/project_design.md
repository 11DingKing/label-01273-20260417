# 企业级招聘系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph 用户端
        A[求职者] -->|访问| B[前端管理系统]
        C[企业HR] -->|访问| B
        D[系统管理员] -->|访问| B
    end
    
    subgraph 前端层
        B --> E[Vue3 + Element Plus]
        E --> F[Axios HTTP Client]
    end
    
    subgraph 网关层
        F --> G[Nginx反向代理]
        G --> H[Spring Security]
    end
    
    subgraph 后端服务层
        H --> I[Controller层]
        I --> J[Service层]
        J --> K[Mapper层]
        K --> L[Entity层]
    end
    
    subgraph 数据层
        K --> M[(MySQL 8.0)]
        J --> N[(Redis缓存)]
    end
    
    subgraph 基础设施
        O[日志系统] --> P[ELK]
        Q[消息队列] --> R[异步通知]
    end
```

## 2. ER图设计

```mermaid
erDiagram
    SYS_USER ||--o{ SYS_USER_ROLE : has
    SYS_ROLE ||--o{ SYS_USER_ROLE : has
    SYS_ROLE ||--o{ SYS_ROLE_MENU : has
    SYS_MENU ||--o{ SYS_ROLE_MENU : has
    
    SYS_USER ||--o| JOB_SEEKER_PROFILE : has
    SYS_USER ||--o| COMPANY_PROFILE : has
    
    COMPANY_PROFILE ||--o{ JOB_POSITION : publishes
    JOB_POSITION ||--o{ JOB_APPLICATION : receives
    JOB_SEEKER_PROFILE ||--o{ JOB_APPLICATION : submits
    JOB_SEEKER_PROFILE ||--o{ RESUME : owns
    
    JOB_APPLICATION ||--o{ INTERVIEW : arranges
    INTERVIEW ||--o{ INTERVIEW_FEEDBACK : has
    
    SYS_USER ||--o{ MESSAGE : receives
    SYS_USER ||--o{ SYS_OPER_LOG : generates

    SYS_USER {
        bigint user_id PK
        varchar username
        varchar password
        varchar email
        varchar phone
        char user_type
        char status
        datetime create_time
    }
    
    SYS_ROLE {
        bigint role_id PK
        varchar role_name
        varchar role_key
        int role_sort
        char status
    }
    
    JOB_SEEKER_PROFILE {
        bigint profile_id PK
        bigint user_id FK
        varchar real_name
        char gender
        date birth_date
        varchar education
        int work_years
        varchar current_city
        varchar expected_salary
        text self_intro
    }
    
    COMPANY_PROFILE {
        bigint company_id PK
        bigint user_id FK
        varchar company_name
        varchar industry
        varchar scale
        varchar address
        text description
        varchar logo_url
        char verify_status
    }
    
    JOB_POSITION {
        bigint position_id PK
        bigint company_id FK
        varchar title
        varchar category
        varchar salary_range
        varchar city
        varchar education_req
        varchar experience_req
        text description
        text requirements
        char status
        int view_count
        datetime publish_time
    }
    
    RESUME {
        bigint resume_id PK
        bigint seeker_id FK
        varchar title
        text content
        varchar file_url
        char is_default
        datetime update_time
    }
    
    JOB_APPLICATION {
        bigint application_id PK
        bigint position_id FK
        bigint seeker_id FK
        bigint resume_id FK
        char status
        datetime apply_time
        text hr_remark
    }
    
    INTERVIEW {
        bigint interview_id PK
        bigint application_id FK
        datetime interview_time
        varchar location
        varchar interviewer
        char interview_type
        char status
        text remark
    }
    
    INTERVIEW_FEEDBACK {
        bigint feedback_id PK
        bigint interview_id FK
        int score
        text evaluation
        char result
        datetime create_time
    }
    
    MESSAGE {
        bigint message_id PK
        bigint sender_id FK
        bigint receiver_id FK
        varchar title
        text content
        char msg_type
        char is_read
        datetime send_time
    }
    
    SYS_OPER_LOG {
        bigint oper_id PK
        varchar title
        varchar method
        varchar oper_param
        varchar oper_ip
        bigint oper_user_id
        datetime oper_time
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /auth/login | 用户登录 |
| POST | /auth/register | 用户注册 |
| POST | /auth/logout | 用户登出 |
| GET | /auth/captcha | 获取验证码 |

### 3.2 用户管理 (SysUserController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /system/user/list | 用户列表 |
| GET | /system/user/{userId} | 用户详情 |
| POST | /system/user | 新增用户 |
| PUT | /system/user | 修改用户 |
| DELETE | /system/user/{userIds} | 删除用户 |
| PUT | /system/user/resetPwd | 重置密码 |
| PUT | /system/user/changeStatus | 修改状态 |

### 3.3 角色管理 (SysRoleController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /system/role/list | 角色列表 |
| POST | /system/role | 新增角色 |
| PUT | /system/role | 修改角色 |
| DELETE | /system/role/{roleIds} | 删除角色 |

### 3.4 求职者模块 (JobSeekerController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /recruit/seeker/profile | 获取个人资料 |
| PUT | /recruit/seeker/profile | 更新个人资料 |
| GET | /recruit/seeker/resume/list | 简历列表 |
| POST | /recruit/seeker/resume | 创建简历 |
| PUT | /recruit/seeker/resume | 更新简历 |
| DELETE | /recruit/seeker/resume/{resumeId} | 删除简历 |
| POST | /recruit/seeker/apply | 投递简历 |
| GET | /recruit/seeker/applications | 我的投递 |

### 3.5 企业模块 (CompanyController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /recruit/company/profile | 企业资料 |
| PUT | /recruit/company/profile | 更新企业资料 |
| GET | /recruit/company/list | 企业列表(公开) |
| GET | /recruit/company/{companyId} | 企业详情 |

### 3.6 职位管理 (PositionController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /recruit/position/list | 职位列表 |
| GET | /recruit/position/{positionId} | 职位详情 |
| POST | /recruit/position | 发布职位 |
| PUT | /recruit/position | 编辑职位 |
| PUT | /recruit/position/status | 上下架职位 |
| DELETE | /recruit/position/{positionIds} | 删除职位 |
| GET | /recruit/position/search | 搜索职位 |

### 3.7 简历筛选 (ApplicationController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /recruit/application/list | 应聘列表 |
| GET | /recruit/application/{applicationId} | 应聘详情 |
| PUT | /recruit/application/status | 更新状态 |
| POST | /recruit/application/collect | 收藏简历 |
| DELETE | /recruit/application/collect/{applicationId} | 取消收藏 |

### 3.8 面试管理 (InterviewController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /recruit/interview/list | 面试列表 |
| POST | /recruit/interview | 安排面试 |
| PUT | /recruit/interview | 更新面试 |
| POST | /recruit/interview/feedback | 提交反馈 |
| PUT | /recruit/interview/result | 录用结果 |

### 3.9 消息通知 (MessageController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /system/message/list | 消息列表 |
| GET | /system/message/{messageId} | 消息详情 |
| PUT | /system/message/read | 标记已读 |
| DELETE | /system/message/{messageIds} | 删除消息 |
| GET | /system/message/unread/count | 未读数量 |

### 3.10 数据统计 (StatisticsController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /recruit/statistics/dashboard | 仪表盘数据 |
| GET | /recruit/statistics/position | 职位统计 |
| GET | /recruit/statistics/application | 投递统计 |
| GET | /recruit/statistics/interview | 面试转化率 |
| GET | /recruit/statistics/trend | 趋势分析 |

## 4. UI/UX 规范

### 4.1 色彩体系
```scss
// 主色调
$primary-color: #409EFF;      // 主蓝色
$success-color: #67C23A;      // 成功绿
$warning-color: #E6A23C;      // 警告橙
$danger-color: #F56C6C;       // 危险红
$info-color: #909399;         // 信息灰

// 文字颜色
$text-primary: #303133;       // 主要文字
$text-regular: #606266;       // 常规文字
$text-secondary: #909399;     // 次要文字
$text-placeholder: #C0C4CC;   // 占位文字

// 背景色
$bg-page: #F5F7FA;            // 页面背景
$bg-card: #FFFFFF;            // 卡片背景
$bg-hover: #F5F7FA;           // 悬停背景

// 边框色
$border-base: #DCDFE6;
$border-light: #E4E7ED;
```

### 4.2 字体规范
```scss
$font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", Arial, sans-serif;

$font-size-extra-large: 20px;  // 大标题
$font-size-large: 18px;        // 标题
$font-size-medium: 16px;       // 小标题
$font-size-base: 14px;         // 正文
$font-size-small: 13px;        // 辅助文字
$font-size-extra-small: 12px;  // 说明文字
```

### 4.3 间距规范
```scss
$spacing-mini: 4px;
$spacing-small: 8px;
$spacing-base: 16px;
$spacing-large: 24px;
$spacing-extra-large: 32px;
```

### 4.4 圆角规范
```scss
$border-radius-small: 4px;
$border-radius-base: 8px;
$border-radius-large: 12px;
$border-radius-round: 20px;
```

### 4.5 阴影规范
```scss
$box-shadow-base: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
$box-shadow-light: 0 2px 8px 0 rgba(0, 0, 0, 0.06);
$box-shadow-dark: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
```

## 5. 目录结构

```
recruit-system/
├── backend/                          # 后端项目
│   ├── src/main/java/com/recruit/
│   │   ├── common/                   # 公共模块
│   │   │   ├── annotation/           # 自定义注解
│   │   │   ├── config/               # 配置类
│   │   │   ├── constant/             # 常量定义
│   │   │   ├── core/                 # 核心基类
│   │   │   ├── enums/                # 枚举类
│   │   │   ├── exception/            # 异常处理
│   │   │   ├── filter/               # 过滤器
│   │   │   └── utils/                # 工具类
│   │   ├── framework/                # 框架配置
│   │   │   ├── aspectj/              # AOP切面
│   │   │   ├── security/             # 安全配置
│   │   │   └── web/                  # Web配置
│   │   └── project/                  # 业务模块
│   │       ├── system/               # 系统管理
│   │       └── recruit/              # 招聘业务
│   └── src/main/resources/
│       ├── application.yml
│       └── mapper/
├── frontend-admin/                   # 前端项目
│   ├── src/
│   │   ├── api/                      # API接口
│   │   ├── assets/                   # 静态资源
│   │   ├── components/               # 公共组件
│   │   ├── layout/                   # 布局组件
│   │   ├── router/                   # 路由配置
│   │   ├── store/                    # 状态管理
│   │   ├── styles/                   # 样式文件
│   │   ├── utils/                    # 工具函数
│   │   └── views/                    # 页面视图
│   └── vite.config.js
├── docs/                             # 文档
├── sql/                              # SQL脚本
├── docker-compose.yml
└── README.md
```

## 6. 角色权限设计

| 角色 | 角色标识 | 权限范围 |
|------|----------|----------|
| 系统管理员 | admin | 全部权限 |
| 企业HR | hr | 企业管理、职位管理、简历筛选、面试管理 |
| 求职者 | seeker | 个人资料、简历管理、职位浏览、投递管理 |

## 7. 状态流转

### 7.1 职位状态
```
草稿(0) -> 已发布(1) -> 已下架(2) -> 已关闭(3)
```

### 7.2 投递状态
```
待处理(0) -> 初筛通过(1) -> 面试邀请(2) -> 面试中(3) -> 录用(4) / 不合适(5)
```

### 7.3 面试状态
```
待确认(0) -> 已确认(1) -> 进行中(2) -> 已完成(3) -> 已取消(4)
```
