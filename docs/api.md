# API 接口文档

## 概述

本文档提供企业级招聘系统的详细 API 接口说明，作为 Knife4j 在线文档的补充。

**基础信息**
- 基础路径: `/api`
- 认证方式: JWT Bearer Token
- 响应格式: JSON

**通用响应格式**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

**错误码说明**
| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 401 | 未认证/Token 过期 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 1. 认证模块

### 1.1 用户登录

**POST** `/auth/login`

**请求参数**
```json
{
  "username": "admin",
  "password": "admin123",
  "code": "1234",
  "uuid": "captcha-uuid"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |
| code | String | 是 | 验证码 |
| uuid | String | 是 | 验证码 UUID |

**响应示例**
```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "expireTime": 1704067200000
  }
}
```

### 1.2 用户注册

**POST** `/auth/register`

**请求参数**
```json
{
  "username": "newuser",
  "password": "password123",
  "confirmPassword": "password123",
  "email": "user@example.com",
  "phone": "13800138000",
  "userType": "2",
  "code": "1234",
  "uuid": "captcha-uuid"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名（4-20位） |
| password | String | 是 | 密码（6-20位） |
| confirmPassword | String | 是 | 确认密码 |
| email | String | 否 | 邮箱 |
| phone | String | 否 | 手机号 |
| userType | String | 是 | 用户类型：1-HR，2-求职者 |
| code | String | 是 | 验证码 |
| uuid | String | 是 | 验证码 UUID |

### 1.3 获取验证码

**GET** `/auth/captcha`

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "uuid": "abc123-def456",
    "img": "data:image/png;base64,..."
  }
}
```

### 1.4 获取用户信息

**GET** `/auth/getInfo`

**请求头**
```
Authorization: Bearer <token>
```

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "user": {
      "userId": 1,
      "username": "admin",
      "nickname": "管理员",
      "email": "admin@example.com",
      "phone": "13800138000",
      "avatar": "",
      "userType": "0"
    },
    "roles": ["admin"],
    "permissions": ["*:*:*"]
  }
}
```

### 1.5 用户登出

**POST** `/auth/logout`

**请求头**
```
Authorization: Bearer <token>
```

---

## 2. 用户管理

### 2.1 用户列表

**GET** `/system/user/list`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码，默认 1 |
| pageSize | Integer | 否 | 每页条数，默认 10 |
| username | String | 否 | 用户名（模糊查询） |
| status | String | 否 | 状态：0-正常，1-停用 |
| userType | String | 否 | 用户类型 |

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "total": 100,
    "rows": [
      {
        "userId": 1,
        "username": "admin",
        "nickname": "管理员",
        "email": "admin@example.com",
        "phone": "13800138000",
        "status": "0",
        "userType": "0",
        "createTime": "2024-01-01 00:00:00"
      }
    ]
  }
}
```

### 2.2 用户详情

**GET** `/system/user/{userId}`

### 2.3 新增用户

**POST** `/system/user`

**请求参数**
```json
{
  "username": "newuser",
  "nickname": "新用户",
  "password": "password123",
  "email": "user@example.com",
  "phone": "13800138000",
  "status": "0",
  "userType": "1",
  "roleIds": [2]
}
```

### 2.4 修改用户

**PUT** `/system/user`

### 2.5 删除用户

**DELETE** `/system/user/{userIds}`

### 2.6 重置密码

**PUT** `/system/user/resetPwd`

```json
{
  "userId": 1,
  "password": "newpassword123"
}
```

### 2.7 修改状态

**PUT** `/system/user/changeStatus`

```json
{
  "userId": 1,
  "status": "1"
}
```

---

## 3. 职位管理

### 3.1 职位列表

**GET** `/recruit/position/list`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页条数 |
| title | String | 否 | 职位名称 |
| category | String | 否 | 职位类别 |
| city | String | 否 | 城市 |
| status | String | 否 | 状态 |
| salaryMin | Integer | 否 | 最低薪资 |
| salaryMax | Integer | 否 | 最高薪资 |

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "total": 50,
    "rows": [
      {
        "positionId": 1,
        "companyId": 1,
        "companyName": "科技创新公司",
        "title": "高级Java开发工程师",
        "category": "技术",
        "salaryMin": 20000,
        "salaryMax": 35000,
        "city": "北京",
        "educationReq": "本科",
        "experienceReq": "3-5年",
        "description": "负责后端系统开发...",
        "requirements": "熟悉 Spring Boot...",
        "status": "1",
        "viewCount": 1234,
        "applicationCount": 56,
        "publishTime": "2024-01-01 10:00:00"
      }
    ]
  }
}
```

### 3.2 职位详情

**GET** `/recruit/position/{positionId}`

### 3.3 发布职位

**POST** `/recruit/position`

**请求参数**
```json
{
  "title": "高级Java开发工程师",
  "category": "技术",
  "salaryMin": 20000,
  "salaryMax": 35000,
  "city": "北京",
  "educationReq": "本科",
  "experienceReq": "3-5年",
  "description": "负责后端系统开发和维护",
  "requirements": "1. 熟悉 Spring Boot 框架\n2. 熟悉 MySQL 数据库",
  "benefits": "五险一金、年终奖、带薪年假",
  "status": "1"
}
```

### 3.4 编辑职位

**PUT** `/recruit/position`

### 3.5 上下架职位

**PUT** `/recruit/position/status`

```json
{
  "positionId": 1,
  "status": "2"
}
```

| 状态值 | 说明 |
|--------|------|
| 0 | 草稿 |
| 1 | 已发布 |
| 2 | 已下架 |
| 3 | 已关闭 |

### 3.6 删除职位

**DELETE** `/recruit/position/{positionIds}`

### 3.7 搜索职位（公开）

**GET** `/recruit/position/search`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | String | 否 | 关键词 |
| city | String | 否 | 城市 |
| category | String | 否 | 类别 |
| education | String | 否 | 学历要求 |
| experience | String | 否 | 经验要求 |
| salaryMin | Integer | 否 | 最低薪资 |
| salaryMax | Integer | 否 | 最高薪资 |

---

## 4. 简历投递

### 4.1 投递列表（HR）

**GET** `/recruit/application/list`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页条数 |
| positionId | Long | 否 | 职位 ID |
| status | String | 否 | 投递状态 |
| keyword | String | 否 | 关键词 |

### 4.2 投递详情

**GET** `/recruit/application/{applicationId}`

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "applicationId": 1,
    "positionId": 1,
    "positionTitle": "高级Java开发工程师",
    "seekerId": 1,
    "seekerName": "李明",
    "resumeId": 1,
    "resume": {
      "title": "李明的简历",
      "content": {}
    },
    "status": "0",
    "applyTime": "2024-01-01 10:00:00",
    "hrRemark": ""
  }
}
```

### 4.3 更新投递状态

**PUT** `/recruit/application/status`

```json
{
  "applicationId": 1,
  "status": "1",
  "remark": "初筛通过，安排面试"
}
```

| 状态值 | 说明 |
|--------|------|
| 0 | 待处理 |
| 1 | 初筛通过 |
| 2 | 面试邀请 |
| 3 | 面试中 |
| 4 | 已录用 |
| 5 | 不合适 |

### 4.4 收藏简历

**POST** `/recruit/application/collect`

```json
{
  "applicationId": 1
}
```

---

## 5. 面试管理

### 5.1 面试列表

**GET** `/recruit/interview/list`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页条数 |
| applicationId | Long | 否 | 投递 ID |
| status | String | 否 | 面试状态 |
| startDate | String | 否 | 开始日期 |
| endDate | String | 否 | 结束日期 |

### 5.2 安排面试

**POST** `/recruit/interview`

```json
{
  "applicationId": 1,
  "interviewTime": "2024-01-15 14:00:00",
  "location": "北京市朝阳区xxx大厦15层会议室",
  "interviewer": "张经理",
  "interviewType": "1",
  "round": 1,
  "remark": "请携带身份证"
}
```

| 面试类型 | 说明 |
|----------|------|
| 1 | 现场面试 |
| 2 | 电话面试 |
| 3 | 视频面试 |

### 5.3 更新面试

**PUT** `/recruit/interview`

### 5.4 提交面试反馈

**POST** `/recruit/interview/feedback`

```json
{
  "interviewId": 1,
  "technicalScore": 85,
  "communicationScore": 90,
  "professionalScore": 80,
  "evaluation": "技术功底扎实，沟通能力良好",
  "result": "1",
  "recommendHire": true
}
```

| 结果值 | 说明 |
|--------|------|
| 1 | 通过 |
| 2 | 待定 |
| 3 | 不通过 |

### 5.5 录用结果

**PUT** `/recruit/interview/result`

```json
{
  "interviewId": 1,
  "result": "hire",
  "offerSalary": 25000,
  "entryDate": "2024-02-01"
}
```

---

## 6. 求职者模块

### 6.1 获取个人资料

**GET** `/recruit/seeker/profile`

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "profileId": 1,
    "userId": 5,
    "realName": "李明",
    "gender": "1",
    "birthDate": "1995-06-15",
    "education": "本科",
    "school": "北京大学",
    "major": "计算机科学",
    "workYears": 5,
    "currentCity": "北京",
    "expectedCity": "北京",
    "expectedSalary": "20-30K",
    "expectedPosition": "Java开发",
    "jobStatus": "1",
    "selfIntro": "5年Java开发经验..."
  }
}
```

### 6.2 更新个人资料

**PUT** `/recruit/seeker/profile`

### 6.3 简历列表

**GET** `/recruit/seeker/resume/list`

### 6.4 创建简历

**POST** `/recruit/seeker/resume`

```json
{
  "title": "Java开发工程师简历",
  "content": {
    "basic": {
      "name": "李明",
      "phone": "13800138000",
      "email": "liming@example.com"
    },
    "education": [
      {
        "school": "北京大学",
        "major": "计算机科学",
        "degree": "本科",
        "startDate": "2013-09",
        "endDate": "2017-07"
      }
    ],
    "experience": [
      {
        "company": "某科技公司",
        "position": "Java开发工程师",
        "startDate": "2017-07",
        "endDate": "2022-06",
        "description": "负责后端系统开发..."
      }
    ],
    "skills": ["Java", "Spring Boot", "MySQL", "Redis"],
    "projects": []
  },
  "isDefault": "1"
}
```

### 6.5 投递简历

**POST** `/recruit/seeker/apply`

```json
{
  "positionId": 1,
  "resumeId": 1
}
```

### 6.6 我的投递记录

**GET** `/recruit/seeker/applications`

---

## 7. 企业模块

### 7.1 获取企业资料

**GET** `/recruit/company/profile`

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "companyId": 1,
    "userId": 2,
    "companyName": "科技创新公司",
    "industry": "互联网",
    "scale": "100-499人",
    "address": "北京市朝阳区xxx大厦",
    "description": "专注于技术创新...",
    "logoUrl": "",
    "website": "https://example.com",
    "contact": "张经理",
    "contactPhone": "13800138000",
    "verifyStatus": "1"
  }
}
```

### 7.2 更新企业资料

**PUT** `/recruit/company/profile`

### 7.3 企业列表（公开）

**GET** `/recruit/company/list`

---

## 8. 消息通知

### 8.1 消息列表

**GET** `/system/message/list`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页条数 |
| msgType | String | 否 | 消息类型 |
| isRead | String | 否 | 是否已读 |

### 8.2 消息详情

**GET** `/system/message/{messageId}`

### 8.3 标记已读

**PUT** `/system/message/read`

```json
{
  "messageIds": [1, 2, 3]
}
```

### 8.4 未读数量

**GET** `/system/message/unread/count`

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "total": 5,
    "system": 2,
    "interview": 3
  }
}
```

---

## 9. 数据统计

### 9.1 仪表盘数据

**GET** `/recruit/statistics/dashboard`

**响应示例**
```json
{
  "code": 200,
  "msg": "成功",
  "data": {
    "positionCount": 50,
    "applicationCount": 200,
    "interviewCount": 30,
    "hireCount": 10,
    "todayApplication": 15,
    "weekApplication": 80
  }
}
```

### 9.2 职位统计

**GET** `/recruit/statistics/position`

### 9.3 投递统计

**GET** `/recruit/statistics/application`

### 9.4 趋势分析

**GET** `/recruit/statistics/trend`

**查询参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| type | String | 否 | 统计类型：day/week/month |
| startDate | String | 否 | 开始日期 |
| endDate | String | 否 | 结束日期 |

---

## 附录

### A. 通用查询参数

| 参数 | 类型 | 说明 |
|------|------|------|
| pageNum | Integer | 页码，从 1 开始 |
| pageSize | Integer | 每页条数，默认 10 |
| orderByColumn | String | 排序字段 |
| isAsc | String | 排序方向：asc/desc |

### B. 认证说明

所有需要认证的接口需要在请求头中携带 Token：

```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

Token 有效期为 24 小时，在有效期内会自动刷新。

### C. 限流说明

| 接口类型 | 限流规则 |
|----------|----------|
| 登录接口 | 同一 IP 每分钟 10 次 |
| 验证码接口 | 同一 IP 每分钟 20 次 |
| 普通接口 | 同一用户每秒 100 次 |
