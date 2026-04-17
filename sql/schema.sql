-- ----------------------------
-- 企业级招聘系统数据库脚本
-- ----------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) DEFAULT '' COMMENT '用户昵称',
  `user_type` varchar(2) DEFAULT '00' COMMENT '用户类型（00系统用户 01HR 02求职者）',
  `email` varchar(50) DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) DEFAULT '' COMMENT '手机号码',
  `sex` char(1) DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(200) DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) DEFAULT '' COMMENT '密码',
  `status` char(1) DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0存在 1删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `idx_user_name` (`user_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 角色表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) NOT NULL COMMENT '角色权限字符串',
  `role_sort` int DEFAULT '0' COMMENT '显示顺序',
  `data_scope` char(1) DEFAULT '1' COMMENT '数据范围',
  `status` char(1) DEFAULT '0' COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0存在 1删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 3. 菜单权限表
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `query` varchar(255) DEFAULT NULL COMMENT '路由参数',
  `is_frame` char(1) DEFAULT '1' COMMENT '是否为外链（0是 1否）',
  `is_cache` char(1) DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
  `menu_type` char(1) DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
  `status` char(1) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) DEFAULT '#' COMMENT '菜单图标',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- ----------------------------
-- 4. 用户和角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联表';

-- ----------------------------
-- 5. 角色和菜单关联表
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和菜单关联表';

-- ----------------------------
-- 6. 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
  `oper_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志主键',
  `title` varchar(50) DEFAULT '' COMMENT '模块标题',
  `business_type` int DEFAULT '0' COMMENT '业务类型',
  `method` varchar(100) DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) DEFAULT '' COMMENT '请求方式',
  `operator_type` int DEFAULT '0' COMMENT '操作类别',
  `oper_name` varchar(50) DEFAULT '' COMMENT '操作人员',
  `oper_user_id` bigint DEFAULT NULL COMMENT '操作人员ID',
  `oper_url` varchar(255) DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) DEFAULT '' COMMENT '返回参数',
  `status` int DEFAULT '0' COMMENT '操作状态',
  `error_msg` varchar(2000) DEFAULT '' COMMENT '错误消息',
  `oper_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `cost_time` bigint DEFAULT '0' COMMENT '消耗时间',
  PRIMARY KEY (`oper_id`),
  KEY `idx_oper_time` (`oper_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志记录';

-- ----------------------------
-- 7. 消息通知表
-- ----------------------------
DROP TABLE IF EXISTS `sys_message`;
CREATE TABLE `sys_message` (
  `message_id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` bigint DEFAULT NULL COMMENT '发送者ID',
  `sender_name` varchar(50) DEFAULT '' COMMENT '发送者名称',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `title` varchar(100) NOT NULL COMMENT '消息标题',
  `content` text COMMENT '消息内容',
  `msg_type` char(1) DEFAULT '0' COMMENT '消息类型（0系统 1面试 2投递 3其他）',
  `is_read` char(1) DEFAULT '0' COMMENT '是否已读（0未读 1已读）',
  `biz_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `biz_type` varchar(50) DEFAULT NULL COMMENT '关联业务类型',
  `send_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`message_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- ----------------------------
-- 8. 企业信息表
-- ----------------------------
DROP TABLE IF EXISTS `company_profile`;
CREATE TABLE `company_profile` (
  `company_id` bigint NOT NULL AUTO_INCREMENT COMMENT '企业ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `company_name` varchar(100) NOT NULL COMMENT '企业名称',
  `short_name` varchar(50) DEFAULT '' COMMENT '企业简称',
  `industry` varchar(50) DEFAULT '' COMMENT '所属行业',
  `scale` varchar(30) DEFAULT '' COMMENT '企业规模',
  `financing_stage` varchar(30) DEFAULT '' COMMENT '融资阶段',
  `company_type` varchar(30) DEFAULT '' COMMENT '企业性质',
  `address` varchar(200) DEFAULT '' COMMENT '企业地址',
  `city` varchar(50) DEFAULT '' COMMENT '所在城市',
  `description` text COMMENT '企业简介',
  `logo_url` varchar(200) DEFAULT '' COMMENT '企业logo',
  `website` varchar(200) DEFAULT '' COMMENT '企业官网',
  `contact_person` varchar(50) DEFAULT '' COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT '' COMMENT '联系电话',
  `contact_email` varchar(50) DEFAULT '' COMMENT '联系邮箱',
  `license_no` varchar(50) DEFAULT '' COMMENT '营业执照号',
  `verify_status` char(1) DEFAULT '0' COMMENT '认证状态（0未认证 1认证中 2已认证 3认证失败）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`company_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业信息表';

-- ----------------------------
-- 9. 求职者信息表
-- ----------------------------
DROP TABLE IF EXISTS `job_seeker_profile`;
CREATE TABLE `job_seeker_profile` (
  `seeker_id` bigint NOT NULL AUTO_INCREMENT COMMENT '求职者ID',
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `real_name` varchar(30) DEFAULT '' COMMENT '真实姓名',
  `gender` char(1) DEFAULT '2' COMMENT '性别（0男 1女 2未知）',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `education` varchar(20) DEFAULT '' COMMENT '最高学历',
  `work_years` int DEFAULT '0' COMMENT '工作年限',
  `current_city` varchar(50) DEFAULT '' COMMENT '当前所在城市',
  `expected_city` varchar(100) DEFAULT '' COMMENT '期望城市',
  `expected_salary` varchar(50) DEFAULT '' COMMENT '期望薪资',
  `expected_position` varchar(100) DEFAULT '' COMMENT '期望职位',
  `expected_industry` varchar(100) DEFAULT '' COMMENT '期望行业',
  `job_status` char(1) DEFAULT '0' COMMENT '求职状态',
  `self_intro` text COMMENT '个人优势',
  `phone` varchar(11) DEFAULT '' COMMENT '手机号',
  `email` varchar(50) DEFAULT '' COMMENT '邮箱',
  `avatar` varchar(200) DEFAULT '' COMMENT '头像',
  `portfolio_url` varchar(200) DEFAULT '' COMMENT '作品集链接',
  `status` char(1) DEFAULT '0' COMMENT '状态',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`seeker_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职者信息表';

-- ----------------------------
-- 10. 职位表
-- ----------------------------
DROP TABLE IF EXISTS `job_position`;
CREATE TABLE `job_position` (
  `position_id` bigint NOT NULL AUTO_INCREMENT COMMENT '职位ID',
  `company_id` bigint NOT NULL COMMENT '企业ID',
  `title` varchar(100) NOT NULL COMMENT '职位名称',
  `category` varchar(50) DEFAULT '' COMMENT '职位类别',
  `tags` varchar(500) DEFAULT '' COMMENT '职位标签JSON',
  `salary_range` varchar(50) DEFAULT '' COMMENT '薪资范围',
  `salary_min` int DEFAULT '0' COMMENT '薪资最小值K',
  `salary_max` int DEFAULT '0' COMMENT '薪资最大值K',
  `city` varchar(50) NOT NULL COMMENT '工作城市',
  `address` varchar(200) DEFAULT '' COMMENT '工作地址',
  `education_req` varchar(20) DEFAULT '' COMMENT '学历要求',
  `experience_req` varchar(30) DEFAULT '' COMMENT '经验要求',
  `description` text COMMENT '职位描述',
  `requirements` text COMMENT '任职要求',
  `benefits` varchar(500) DEFAULT '' COMMENT '职位福利JSON',
  `headcount` int DEFAULT '1' COMMENT '招聘人数',
  `status` char(1) DEFAULT '0' COMMENT '状态（0草稿 1已发布 2已下架 3已关闭）',
  `view_count` int DEFAULT '0' COMMENT '浏览次数',
  `apply_count` int DEFAULT '0' COMMENT '投递数量',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`position_id`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_status` (`status`),
  KEY `idx_city` (`city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位表';

-- ----------------------------
-- 11. 简历表
-- ----------------------------
DROP TABLE IF EXISTS `resume`;
CREATE TABLE `resume` (
  `resume_id` bigint NOT NULL AUTO_INCREMENT COMMENT '简历ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID',
  `title` varchar(100) NOT NULL COMMENT '简历标题',
  `content` longtext COMMENT '简历内容JSON',
  `file_url` varchar(200) DEFAULT '' COMMENT '简历文件URL',
  `file_name` varchar(100) DEFAULT '' COMMENT '文件名',
  `is_default` char(1) DEFAULT '0' COMMENT '是否默认（0否 1是）',
  `is_public` char(1) DEFAULT '0' COMMENT '是否公开',
  `completeness` int DEFAULT '0' COMMENT '简历完整度',
  `last_update_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `status` char(1) DEFAULT '0' COMMENT '状态',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`resume_id`),
  KEY `idx_seeker_id` (`seeker_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历表';

-- ----------------------------
-- 12. 职位申请/投递表
-- ----------------------------
DROP TABLE IF EXISTS `job_application`;
CREATE TABLE `job_application` (
  `application_id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `position_id` bigint NOT NULL COMMENT '职位ID',
  `seeker_id` bigint NOT NULL COMMENT '求职者ID',
  `resume_id` bigint DEFAULT NULL COMMENT '简历ID',
  `status` char(1) DEFAULT '0' COMMENT '状态（0待处理 1初筛通过 2面试邀请 3面试中 4已录用 5不合适）',
  `apply_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
  `hr_remark` varchar(500) DEFAULT '' COMMENT 'HR备注',
  `is_collected` char(1) DEFAULT '0' COMMENT '是否收藏',
  `collect_time` datetime DEFAULT NULL COMMENT '收藏时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`application_id`),
  UNIQUE KEY `uk_position_seeker` (`position_id`,`seeker_id`),
  KEY `idx_seeker_id` (`seeker_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位申请表';

-- ----------------------------
-- 13. 面试表
-- ----------------------------
DROP TABLE IF EXISTS `interview`;
CREATE TABLE `interview` (
  `interview_id` bigint NOT NULL AUTO_INCREMENT COMMENT '面试ID',
  `application_id` bigint NOT NULL COMMENT '申请ID',
  `interview_time` datetime NOT NULL COMMENT '面试时间',
  `location` varchar(200) DEFAULT '' COMMENT '面试地点',
  `interviewer` varchar(50) DEFAULT '' COMMENT '面试官',
  `contact_info` varchar(100) DEFAULT '' COMMENT '联系方式',
  `interview_type` char(1) DEFAULT '0' COMMENT '面试类型（0现场 1视频 2电话）',
  `round` int DEFAULT '1' COMMENT '面试轮次',
  `status` char(1) DEFAULT '0' COMMENT '状态（0待确认 1已确认 2进行中 3已完成 4已取消）',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`interview_id`),
  KEY `idx_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试表';

-- ----------------------------
-- 14. 面试反馈表
-- ----------------------------
DROP TABLE IF EXISTS `interview_feedback`;
CREATE TABLE `interview_feedback` (
  `feedback_id` bigint NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `interview_id` bigint NOT NULL COMMENT '面试ID',
  `score` int DEFAULT NULL COMMENT '综合评分1-5',
  `professional_score` int DEFAULT NULL COMMENT '专业能力评分',
  `communication_score` int DEFAULT NULL COMMENT '沟通能力评分',
  `teamwork_score` int DEFAULT NULL COMMENT '团队协作评分',
  `evaluation` text COMMENT '综合评价',
  `strengths` text COMMENT '优点',
  `weaknesses` text COMMENT '不足',
  `result` char(1) DEFAULT '0' COMMENT '结果（0待定 1通过 2不通过）',
  `recommend` char(1) DEFAULT '0' COMMENT '是否推荐录用',
  `submit_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`feedback_id`),
  KEY `idx_interview_id` (`interview_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试反馈表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 角色数据
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'admin', 1, '1', '0', '0', 'admin', NOW(), '', NULL, '超级管理员');
INSERT INTO `sys_role` VALUES (2, '企业HR', 'hr', 2, '2', '0', '0', 'admin', NOW(), '', NULL, '企业HR');
INSERT INTO `sys_role` VALUES (3, '求职者', 'seeker', 3, '5', '0', '0', 'admin', NOW(), '', NULL, '求职者');

-- 菜单数据
INSERT INTO `sys_menu` VALUES (1, '系统管理', 0, 1, 'system', NULL, '', '1', '0', 'M', '0', '0', '', 'setting', '0', 'admin', NOW(), '', NULL, '系统管理目录');
INSERT INTO `sys_menu` VALUES (2, '招聘管理', 0, 2, 'recruit', NULL, '', '1', '0', 'M', '0', '0', '', 'peoples', '0', 'admin', NOW(), '', NULL, '招聘管理目录');
INSERT INTO `sys_menu` VALUES (3, '数据统计', 0, 3, 'statistics', NULL, '', '1', '0', 'M', '0', '0', '', 'chart', '0', 'admin', NOW(), '', NULL, '数据统计目录');

INSERT INTO `sys_menu` VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', '1', '0', 'C', '0', '0', 'system:user:list', 'user', '0', 'admin', NOW(), '', NULL, '用户管理菜单');
INSERT INTO `sys_menu` VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', '1', '0', 'C', '0', '0', 'system:role:list', 'peoples', '0', 'admin', NOW(), '', NULL, '角色管理菜单');
INSERT INTO `sys_menu` VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', '1', '0', 'C', '0', '0', 'system:menu:list', 'tree-table', '0', 'admin', NOW(), '', NULL, '菜单管理菜单');
INSERT INTO `sys_menu` VALUES (103, '操作日志', 1, 4, 'operlog', 'system/operlog/index', '', '1', '0', 'C', '0', '0', 'system:operlog:list', 'form', '0', 'admin', NOW(), '', NULL, '操作日志菜单');

INSERT INTO `sys_menu` VALUES (200, '职位管理', 2, 1, 'position', 'recruit/position/index', '', '1', '0', 'C', '0', '0', 'recruit:position:list', 'documentation', '0', 'admin', NOW(), '', NULL, '职位管理菜单');
INSERT INTO `sys_menu` VALUES (201, '简历筛选', 2, 2, 'application', 'recruit/application/index', '', '1', '0', 'C', '0', '0', 'recruit:application:list', 'list', '0', 'admin', NOW(), '', NULL, '简历筛选菜单');
INSERT INTO `sys_menu` VALUES (202, '面试管理', 2, 3, 'interview', 'recruit/interview/index', '', '1', '0', 'C', '0', '0', 'recruit:interview:list', 'date', '0', 'admin', NOW(), '', NULL, '面试管理菜单');
INSERT INTO `sys_menu` VALUES (203, '企业审核', 2, 4, 'company-audit', 'recruit/company-audit/index', '', '1', '0', 'C', '0', '0', 'recruit:company:audit', 'stamp', '0', 'admin', NOW(), '', NULL, '企业审核菜单（管理员专用）');
INSERT INTO `sys_menu` VALUES (204, '我的企业', 2, 5, 'my-company', 'recruit/my-company/index', '', '1', '0', 'C', '0', '0', 'recruit:company:edit', 'office-building', '0', 'admin', NOW(), '', NULL, '企业信息维护菜单（HR专用）');

INSERT INTO `sys_menu` VALUES (300, '数据看板', 3, 1, 'dashboard', 'statistics/dashboard/index', '', '1', '0', 'C', '0', '0', 'statistics:dashboard:view', 'dashboard', '0', 'admin', NOW(), '', NULL, '数据看板菜单');

-- 用户数据（密码: admin123）
INSERT INTO `sys_user` VALUES (1, 'admin', '系统管理员', '00', 'admin@recruit.com', '13800000000', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '管理员');
INSERT INTO `sys_user` VALUES (2, 'hr001', '测试HR', '01', 'hr@test.com', '13800000001', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, 'HR测试账号');
INSERT INTO `sys_user` VALUES (3, 'seeker001', '测试求职者', '02', 'seeker@test.com', '13800000002', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '求职者测试账号');

-- 用户角色关联
INSERT INTO `sys_user_role` VALUES (1, 1);
INSERT INTO `sys_user_role` VALUES (2, 2);
INSERT INTO `sys_user_role` VALUES (3, 3);

-- 角色菜单关联（管理员拥有所有菜单）
INSERT INTO `sys_role_menu` VALUES (1, 1);
INSERT INTO `sys_role_menu` VALUES (1, 2);
INSERT INTO `sys_role_menu` VALUES (1, 3);
INSERT INTO `sys_role_menu` VALUES (1, 100);
INSERT INTO `sys_role_menu` VALUES (1, 101);
INSERT INTO `sys_role_menu` VALUES (1, 102);
INSERT INTO `sys_role_menu` VALUES (1, 103);
INSERT INTO `sys_role_menu` VALUES (1, 200);
INSERT INTO `sys_role_menu` VALUES (1, 201);
INSERT INTO `sys_role_menu` VALUES (1, 202);
INSERT INTO `sys_role_menu` VALUES (1, 203);
INSERT INTO `sys_role_menu` VALUES (1, 300);

-- HR角色菜单
INSERT INTO `sys_role_menu` VALUES (2, 2);
INSERT INTO `sys_role_menu` VALUES (2, 3);
INSERT INTO `sys_role_menu` VALUES (2, 200);
INSERT INTO `sys_role_menu` VALUES (2, 201);
INSERT INTO `sys_role_menu` VALUES (2, 202);
INSERT INTO `sys_role_menu` VALUES (2, 204);
INSERT INTO `sys_role_menu` VALUES (2, 300);

-- 测试企业数据
INSERT INTO `company_profile` VALUES (1, 2, '科技创新有限公司', '科创', '互联网', '100-499人', 'B轮', '民营企业', '北京市海淀区中关村大街1号', '北京', '专注于人工智能和大数据领域的创新型科技公司，致力于为企业提供智能化解决方案。', '', 'https://www.tech.com', '张HR', '13800000001', 'hr@tech.com', '', '2', '0', '0', 'admin', NOW(), '', NULL);

-- 测试求职者数据
INSERT INTO `job_seeker_profile` VALUES (1, 3, '李明', '0', '1995-06-15', '本科', 3, '北京', '北京,上海', '15-25K', 'Java开发工程师', '互联网', '0', '3年Java开发经验，熟悉Spring Boot、MyBatis等主流框架，有大型项目经验。', '13800000002', 'seeker@test.com', '', '', '0', '0', 'admin', NOW(), '', NULL);

-- 测试职位数据
INSERT INTO `job_position` VALUES (1, 1, 'Java高级开发工程师', '技术', '["Java","Spring Boot","微服务"]', '20-35K', 20, 35, '北京', '海淀区中关村', '本科', '3-5年', '负责公司核心系统的设计与开发，参与技术架构设计，带领团队完成项目交付。', '1. 本科及以上学历，计算机相关专业\n2. 3年以上Java开发经验\n3. 熟悉Spring Boot、MyBatis等主流框架\n4. 有微服务架构经验优先', '["五险一金","年终奖","带薪年假","弹性工作"]', 3, '1', 156, 12, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (2, 1, '前端开发工程师', '技术', '["Vue","React","TypeScript"]', '15-25K', 15, 25, '北京', '海淀区中关村', '本科', '2-3年', '负责公司Web前端开发工作，与后端工程师配合完成产品功能开发。', '1. 本科及以上学历\n2. 2年以上前端开发经验\n3. 熟悉Vue或React框架\n4. 有TypeScript经验优先', '["五险一金","年终奖","带薪年假"]', 2, '1', 89, 7, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

-- =====================================================
-- 以下是丰富的测试数据，用于功能演示
-- =====================================================

-- 更多用户数据（密码: admin123）
INSERT INTO `sys_user` VALUES (4, 'hr002', '王芳', '01', 'wangfang@bytedance.com', '13900000001', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '字节跳动HR');
INSERT INTO `sys_user` VALUES (5, 'hr003', '刘强', '01', 'liuqiang@alibaba.com', '13900000002', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '阿里巴巴HR');
INSERT INTO `sys_user` VALUES (6, 'seeker002', '张伟', '02', 'zhangwei@gmail.com', '13800000003', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '求职者');
INSERT INTO `sys_user` VALUES (7, 'seeker003', '陈雪', '02', 'chenxue@163.com', '13800000004', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '求职者');
INSERT INTO `sys_user` VALUES (8, 'seeker004', '王小明', '02', 'xiaoming@qq.com', '13800000005', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '求职者');
INSERT INTO `sys_user` VALUES (9, 'seeker005', '赵丽', '02', 'zhaoli@outlook.com', '13800000006', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '求职者');
INSERT INTO `sys_user` VALUES (10, 'seeker006', '孙鹏', '02', 'sunpeng@hotmail.com', '13800000007', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '求职者');

-- 用户角色关联
INSERT INTO `sys_user_role` VALUES (4, 2);
INSERT INTO `sys_user_role` VALUES (5, 2);
INSERT INTO `sys_user_role` VALUES (6, 3);
INSERT INTO `sys_user_role` VALUES (7, 3);
INSERT INTO `sys_user_role` VALUES (8, 3);
INSERT INTO `sys_user_role` VALUES (9, 3);
INSERT INTO `sys_user_role` VALUES (10, 3);

-- 更多企业数据
INSERT INTO `company_profile` VALUES (2, 4, '字节跳动科技有限公司', '字节', '互联网', '10000人以上', '已上市', '民营企业', '北京市海淀区方正大厦', '北京', '字节跳动是一家全球化的技术公司，旗下产品包括今日头条、抖音、西瓜视频等。', '', 'https://www.bytedance.com', '王芳', '13900000001', 'hr@bytedance.com', '', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (3, 5, '阿里巴巴集团', '阿里', '电子商务', '10000人以上', '已上市', '民营企业', '浙江省杭州市余杭区文一西路969号', '杭州', '阿里巴巴集团是全球最大的电子商务公司之一，业务涵盖电商、云计算、数字媒体等领域。', '', 'https://www.alibaba.com', '刘强', '13900000002', 'hr@alibaba.com', '', '2', '0', '0', 'admin', NOW(), '', NULL);

-- 更多求职者资料
INSERT INTO `job_seeker_profile` VALUES (2, 6, '张伟', '0', '1993-03-20', '硕士', 5, '上海', '上海,杭州', '25-40K', '产品经理', '互联网', '1', '5年互联网产品经验，曾主导过多款千万级用户产品，对用户增长和商业化有深入理解。', '13800000003', 'zhangwei@gmail.com', '', 'https://portfolio.example.com', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_seeker_profile` VALUES (3, 7, '陈雪', '1', '1996-08-10', '本科', 2, '北京', '北京,深圳', '12-20K', 'UI设计师', '互联网', '0', '2年UI设计经验，擅长移动端界面设计，熟练使用Figma、Sketch等设计工具。', '13800000004', 'chenxue@163.com', '', '', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_seeker_profile` VALUES (4, 8, '王小明', '0', '1998-12-05', '本科', 1, '深圳', '深圳,广州', '10-15K', '前端开发', '互联网', '3', '应届毕业生，熟悉Vue、React等前端框架，有多个实习和个人项目经验。', '13800000005', 'xiaoming@qq.com', '', 'https://github.com/xiaoming', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_seeker_profile` VALUES (5, 9, '赵丽', '1', '1994-05-18', '本科', 4, '杭州', '杭州,上海', '18-28K', '数据分析师', '互联网', '1', '4年数据分析经验，精通SQL、Python、Tableau，有丰富的业务分析和数据建模经验。', '13800000006', 'zhaoli@outlook.com', '', '', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_seeker_profile` VALUES (6, 10, '孙鹏', '0', '1992-09-25', '硕士', 6, '北京', '北京', '30-50K', '架构师', '互联网', '1', '6年后端开发经验，精通分布式系统设计，有大型互联网公司架构设计经验。', '13800000007', 'sunpeng@hotmail.com', '', '', '0', '0', 'admin', NOW(), '', NULL);

-- 更多职位数据
INSERT INTO `job_position` VALUES (3, 1, '产品经理', '产品', '["B端","SaaS","数据分析"]', '25-40K', 25, 40, '北京', '海淀区中关村', '本科', '3-5年', '负责公司SaaS产品的规划与设计，制定产品路线图，协调研发资源推动产品落地。', '1. 本科及以上学历\n2. 3年以上B端产品经验\n3. 有SaaS产品经验优先\n4. 良好的沟通协调能力', '["五险一金","期权激励","带薪年假"]', 1, '1', 65, 4, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (4, 2, '算法工程师', '技术', '["机器学习","深度学习","Python"]', '35-60K', 35, 60, '北京', '海淀区方正大厦', '硕士', '3-5年', '负责推荐算法的研发与优化，提升内容分发效率和用户体验。', '1. 硕士及以上学历，计算机/数学相关专业\n2. 扎实的机器学习理论基础\n3. 熟悉TensorFlow/PyTorch\n4. 有推荐系统经验优先', '["六险一金","股票期权","免费三餐","健身房"]', 2, '1', 120, 6, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (5, 2, '高级产品经理', '产品', '["短视频","用户增长","商业化"]', '40-70K', 40, 70, '北京', '海淀区方正大厦', '本科', '5-10年', '负责抖音相关产品线的规划设计，制定增长策略，推动商业化进程。', '1. 本科及以上学历\n2. 5年以上产品经验\n3. 有短视频/社交产品经验优先\n4. 优秀的数据分析能力', '["六险一金","股票期权","免费三餐"]', 1, '1', 200, 15, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (6, 3, 'Java架构师', '技术', '["Spring Cloud","分布式","微服务"]', '50-80K', 50, 80, '杭州', '余杭区阿里园区', '本科', '5-10年', '负责电商交易系统架构设计，解决高并发、高可用技术挑战。', '1. 本科及以上学历\n2. 8年以上Java开发经验\n3. 精通分布式系统设计\n4. 有大型电商系统经验优先', '["六险一金","股票","餐补","住房补贴"]', 2, '1', 180, 10, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (7, 3, '数据分析师', '产品', '["SQL","Python","Tableau"]', '20-35K', 20, 35, '杭州', '余杭区阿里园区', '本科', '2-3年', '负责业务数据分析，产出数据报告，支持业务决策。', '1. 本科及以上学历，统计学/数学相关专业优先\n2. 精通SQL，熟悉Python\n3. 有电商数据分析经验优先', '["六险一金","股票","餐补"]', 3, '1', 95, 8, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (8, 1, 'UI设计师', '设计', '["Figma","Sketch","B端设计"]', '15-25K', 15, 25, '北京', '海淀区中关村', '本科', '2-3年', '负责公司产品的UI设计，制定设计规范，提升产品视觉体验。', '1. 本科及以上学历，设计相关专业\n2. 2年以上UI设计经验\n3. 熟练使用Figma、Sketch\n4. 有B端产品设计经验优先', '["五险一金","年终奖","带薪年假"]', 1, '1', 55, 3, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (9, 2, '测试开发工程师', '技术', '["自动化测试","Python","Selenium"]', '18-30K', 18, 30, '北京', '海淀区方正大厦', '本科', '2-3年', '负责自动化测试框架开发，提升测试效率和质量。', '1. 本科及以上学历\n2. 2年以上测试开发经验\n3. 熟悉Python，有自动化测试经验\n4. 了解CI/CD流程', '["六险一金","股票期权","免费三餐"]', 2, '1', 70, 5, NOW(), NULL, '0', 'admin', NOW(), '', NULL);

INSERT INTO `job_position` VALUES (10, 1, '运维工程师', '技术', '["Linux","Docker","Kubernetes"]', '18-30K', 18, 30, '北京', '海淀区中关村', '本科', '2-3年', '负责公司服务器运维工作，保障系统稳定运行。', '1. 本科及以上学历\n2. 2年以上运维经验\n3. 熟悉Linux系统\n4. 有K8s经验优先', '["五险一金","年终奖","带薪年假"]', 1, '0', 0, 0, NULL, NULL, '0', 'admin', NOW(), '', NULL);

-- 简历数据
INSERT INTO `resume` VALUES (1, 1, 'Java开发工程师简历', '{"education":[{"school":"北京理工大学","major":"软件工程","degree":"本科","startDate":"2013-09","endDate":"2017-06"}],"experience":[{"company":"某科技公司","position":"Java开发","startDate":"2017-07","endDate":"2020-06","description":"负责后端系统开发"},{"company":"某互联网公司","position":"高级Java开发","startDate":"2020-07","endDate":"至今","description":"负责核心系统架构设计"}],"skills":["Java","Spring Boot","MySQL","Redis","微服务"]}', '', '', '1', '1', 85, NOW(), '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `resume` VALUES (2, 2, '产品经理简历', '{"education":[{"school":"清华大学","major":"工商管理","degree":"硕士","startDate":"2015-09","endDate":"2018-06"}],"experience":[{"company":"腾讯","position":"产品经理","startDate":"2018-07","endDate":"2021-06","description":"负责QQ音乐产品设计"},{"company":"美团","position":"高级产品经理","startDate":"2021-07","endDate":"至今","description":"负责外卖商家端产品"}],"skills":["产品设计","数据分析","项目管理","Axure","SQL"]}', '', '', '1', '1', 90, NOW(), '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `resume` VALUES (3, 3, 'UI设计师简历', '{"education":[{"school":"中央美术学院","major":"视觉传达","degree":"本科","startDate":"2016-09","endDate":"2020-06"}],"experience":[{"company":"某设计公司","position":"UI设计师","startDate":"2020-07","endDate":"至今","description":"负责移动端界面设计"}],"skills":["Figma","Sketch","Photoshop","Illustrator"]}', '', '', '1', '1', 75, NOW(), '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `resume` VALUES (4, 4, '前端开发简历', '{"education":[{"school":"深圳大学","major":"计算机科学","degree":"本科","startDate":"2018-09","endDate":"2022-06"}],"experience":[{"company":"某科技公司","position":"前端实习生","startDate":"2021-07","endDate":"2022-06","description":"参与公司官网开发"}],"skills":["Vue","React","JavaScript","CSS","HTML"]}', '', '', '1', '1', 70, NOW(), '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `resume` VALUES (5, 5, '数据分析师简历', '{"education":[{"school":"浙江大学","major":"统计学","degree":"本科","startDate":"2014-09","endDate":"2018-06"}],"experience":[{"company":"网易","position":"数据分析师","startDate":"2018-07","endDate":"至今","description":"负责游戏业务数据分析"}],"skills":["SQL","Python","Tableau","Excel","数据建模"]}', '', '', '1', '1', 88, NOW(), '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `resume` VALUES (6, 6, '架构师简历', '{"education":[{"school":"北京大学","major":"计算机科学","degree":"硕士","startDate":"2012-09","endDate":"2015-06"}],"experience":[{"company":"百度","position":"高级工程师","startDate":"2015-07","endDate":"2019-06","description":"负责搜索架构优化"},{"company":"京东","position":"架构师","startDate":"2019-07","endDate":"至今","description":"负责交易系统架构设计"}],"skills":["Java","分布式系统","微服务","高并发","架构设计"]}', '', '', '1', '1', 95, NOW(), '0', '0', 'admin', NOW(), '', NULL);

-- 投递记录数据
INSERT INTO `job_application` VALUES (1, 1, 1, 1, '1', DATE_SUB(NOW(), INTERVAL 5 DAY), '技术背景不错', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (2, 2, 4, 4, '0', DATE_SUB(NOW(), INTERVAL 3 DAY), '', '0', NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (3, 3, 2, 2, '2', DATE_SUB(NOW(), INTERVAL 7 DAY), '产品经验丰富', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (4, 4, 6, 6, '3', DATE_SUB(NOW(), INTERVAL 10 DAY), '架构能力强', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (5, 5, 2, 2, '1', DATE_SUB(NOW(), INTERVAL 4 DAY), '', '0', NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (6, 6, 6, 6, '4', DATE_SUB(NOW(), INTERVAL 15 DAY), '非常优秀，已发offer', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (7, 7, 5, 5, '0', DATE_SUB(NOW(), INTERVAL 2 DAY), '', '0', NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (8, 8, 3, 3, '5', DATE_SUB(NOW(), INTERVAL 8 DAY), '设计风格不太符合', '0', NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (9, 1, 6, 6, '2', DATE_SUB(NOW(), INTERVAL 1 DAY), '高级人才，优先处理', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (10, 4, 1, 1, '0', NOW(), '', '0', NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (11, 9, 4, 4, '1', DATE_SUB(NOW(), INTERVAL 6 DAY), '', '0', NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_application` VALUES (12, 2, 1, 1, '3', DATE_SUB(NOW(), INTERVAL 12 DAY), '', '0', NULL, '0', 'admin', NOW(), '', NULL);

-- 面试数据
INSERT INTO `interview` VALUES (1, 1, DATE_ADD(NOW(), INTERVAL 2 DAY), '北京市海淀区中关村大街1号 3层会议室', '技术总监张三', '13800001111', '0', 1, '1', '请携带身份证', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (2, 3, DATE_ADD(NOW(), INTERVAL 3 DAY), '线上-腾讯会议', '产品VP李四', 'meeting123456', '1', 1, '0', '准备好作品集', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (3, 4, DATE_SUB(NOW(), INTERVAL 2 DAY), '北京市海淀区方正大厦 5层', '架构组负责人王五', '13800002222', '0', 1, '3', '', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (4, 4, DATE_ADD(NOW(), INTERVAL 5 DAY), '北京市海淀区方正大厦 8层', 'CTO办公室', '13800003333', '0', 2, '0', '终面', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (5, 6, DATE_SUB(NOW(), INTERVAL 5 DAY), '杭州市余杭区阿里园区', 'P9技术专家', '13800004444', '0', 1, '3', '', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (6, 6, DATE_SUB(NOW(), INTERVAL 3 DAY), '杭州市余杭区阿里园区', 'HR负责人', '13800005555', '0', 2, '3', 'HR面', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (7, 9, DATE_ADD(NOW(), INTERVAL 1 DAY), '北京市海淀区中关村大街1号', '技术经理', '13800006666', '0', 1, '1', '第一轮技术面', '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview` VALUES (8, 12, DATE_SUB(NOW(), INTERVAL 1 DAY), '线上-飞书会议', '前端负责人', 'feishu888888', '1', 1, '2', '', '0', 'admin', NOW(), '', NULL);

-- 面试反馈数据
INSERT INTO `interview_feedback` VALUES (1, 3, 4, 5, 4, 4, '候选人技术能力扎实，分布式系统设计经验丰富，架构思维清晰。', '技术深度好，沟通表达清晰，有大型项目经验', '对业务理解可以再深入一些', '1', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview_feedback` VALUES (2, 5, 5, 5, 5, 5, '非常优秀的候选人，技术能力和架构设计能力都很出色，强烈推荐录用。', '技术全面，架构能力强，有大厂背景', '薪资预期较高', '1', '1', NOW(), '0', 'admin', NOW(), '', NULL);
INSERT INTO `interview_feedback` VALUES (3, 6, 4, 4, 5, 4, '候选人综合素质不错，通过HR面试，可以发放offer。', '沟通能力强，职业规划清晰', '无明显不足', '1', '1', NOW(), '0', 'admin', NOW(), '', NULL);

-- 消息通知数据
INSERT INTO `sys_message` VALUES (1, NULL, '系统', 3, '欢迎使用招聘系统', '欢迎您注册成为我们平台的用户，祝您求职顺利！', '0', '1', NULL, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), '0');
INSERT INTO `sys_message` VALUES (2, 2, '科技创新有限公司', 3, '简历已被查看', '您投递的【Java高级开发工程师】职位，简历已被HR查看。', '2', '1', 1, 'application', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), '0');
INSERT INTO `sys_message` VALUES (3, 2, '科技创新有限公司', 3, '面试邀请', '恭喜您！您已通过【Java高级开发工程师】职位的简历筛选，诚邀您参加面试。面试时间：后天上午10:00，地点：海淀区中关村大街1号。', '1', '0', 1, 'interview', DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, '0');
INSERT INTO `sys_message` VALUES (4, NULL, '系统', 6, '欢迎使用招聘系统', '欢迎您注册成为我们平台的用户，祝您求职顺利！', '0', '1', NULL, NULL, DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), '0');
INSERT INTO `sys_message` VALUES (5, 4, '字节跳动', 6, '简历初筛通过', '您投递的【算法工程师】职位，已通过初筛，请等待后续面试通知。', '2', '0', 4, 'application', DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, '0');
INSERT INTO `sys_message` VALUES (6, NULL, '系统', 2, '有新的简历投递', '您发布的【Java高级开发工程师】职位收到了新的简历投递，请及时处理。', '2', '0', 10, 'application', NOW(), NULL, '0');
INSERT INTO `sys_message` VALUES (7, NULL, '系统', 7, '欢迎使用招聘系统', '欢迎您注册成为我们平台的用户，祝您求职顺利！', '0', '1', NULL, NULL, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), '0');
INSERT INTO `sys_message` VALUES (8, 2, '科技创新有限公司', 7, '简历不太匹配', '感谢您投递【UI设计师】职位，经过评估，您的背景与该职位匹配度不高，建议您尝试其他更适合的职位。', '2', '0', 8, 'application', DATE_SUB(NOW(), INTERVAL 4 DAY), NULL, '0');
INSERT INTO `sys_message` VALUES (9, 5, '阿里巴巴', 6, 'Offer发放通知', '恭喜您！您已成功通过【Java架构师】职位的所有面试环节，我们将向您发放正式Offer，请注意查收邮件。', '2', '0', 6, 'application', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, '0');
INSERT INTO `sys_message` VALUES (10, NULL, '系统', 9, '面试提醒', '您明天有一场面试：【Java高级开发工程师】，时间：10:00，地点：北京市海淀区中关村大街1号。请准时参加！', '1', '0', 7, 'interview', NOW(), NULL, '0');

-- 操作日志数据（管理平台数据）
INSERT INTO `sys_oper_log` VALUES (1, '用户管理', 1, 'com.recruit.project.system.controller.SysUserController.add()', 'POST', 1, 'admin', 1, '/api/system/user', '127.0.0.1', '内网IP', '{"userName":"hr001","nickName":"测试HR","userType":"01","email":"hr@test.com"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 15 DAY), 58);
INSERT INTO `sys_oper_log` VALUES (2, '用户管理', 1, 'com.recruit.project.system.controller.SysUserController.add()', 'POST', 1, 'admin', 1, '/api/system/user', '127.0.0.1', '内网IP', '{"userName":"seeker001","nickName":"测试求职者","userType":"02","email":"seeker@test.com"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 15 DAY), 45);
INSERT INTO `sys_oper_log` VALUES (3, '职位管理', 1, 'com.recruit.project.recruit.controller.PositionController.publish()', 'POST', 1, 'hr001', 2, '/api/recruit/position', '127.0.0.1', '内网IP', '{"title":"Java高级开发工程师","category":"技术","city":"北京"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 14 DAY), 120);
INSERT INTO `sys_oper_log` VALUES (4, '职位管理', 1, 'com.recruit.project.recruit.controller.PositionController.publish()', 'POST', 1, 'hr001', 2, '/api/recruit/position', '127.0.0.1', '内网IP', '{"title":"前端开发工程师","category":"技术","city":"北京"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 14 DAY), 98);
INSERT INTO `sys_oper_log` VALUES (5, '职位管理', 2, 'com.recruit.project.recruit.controller.PositionController.changeStatus()', 'PUT', 1, 'hr001', 2, '/api/recruit/position/status', '127.0.0.1', '内网IP', '{"positionId":1,"status":"1"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 13 DAY), 35);
INSERT INTO `sys_oper_log` VALUES (6, '简历投递', 1, 'com.recruit.project.recruit.controller.ApplicationController.apply()', 'POST', 1, 'seeker001', 3, '/api/recruit/application', '127.0.0.1', '内网IP', '{"positionId":1,"resumeId":1}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 12 DAY), 88);
INSERT INTO `sys_oper_log` VALUES (7, '投递管理', 2, 'com.recruit.project.recruit.controller.ApplicationController.updateStatus()', 'PUT', 1, 'hr001', 2, '/api/recruit/application/status', '127.0.0.1', '内网IP', '{"applicationId":1,"status":"1","remark":"技术背景不错"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 10 DAY), 42);
INSERT INTO `sys_oper_log` VALUES (8, '面试管理', 1, 'com.recruit.project.recruit.controller.InterviewController.add()', 'POST', 1, 'hr001', 2, '/api/recruit/interview', '127.0.0.1', '内网IP', '{"applicationId":1,"interviewTime":"2024-01-20 10:00:00","location":"海淀区中关村"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 8 DAY), 156);
INSERT INTO `sys_oper_log` VALUES (9, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'admin', 1, '/api/auth/login', '192.168.1.100', '内网IP', '{"userName":"admin"}', '{"code":200,"msg":"登录成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 7 DAY), 234);
INSERT INTO `sys_oper_log` VALUES (10, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'hr001', 2, '/api/auth/login', '192.168.1.101', '内网IP', '{"userName":"hr001"}', '{"code":200,"msg":"登录成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 6 DAY), 198);
INSERT INTO `sys_oper_log` VALUES (11, '职位管理', 1, 'com.recruit.project.recruit.controller.PositionController.publish()', 'POST', 1, 'hr002', 4, '/api/recruit/position', '10.0.0.55', '内网IP', '{"title":"算法工程师","category":"技术","city":"北京"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 6 DAY), 115);
INSERT INTO `sys_oper_log` VALUES (12, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'seeker001', 3, '/api/auth/login', '192.168.1.102', '内网IP', '{"userName":"seeker001"}', '{"code":200,"msg":"登录成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 5 DAY), 187);
INSERT INTO `sys_oper_log` VALUES (13, '简历投递', 1, 'com.recruit.project.recruit.controller.ApplicationController.apply()', 'POST', 1, 'seeker002', 6, '/api/recruit/application', '192.168.1.103', '内网IP', '{"positionId":3,"resumeId":2}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 5 DAY), 76);
INSERT INTO `sys_oper_log` VALUES (14, '投递管理', 2, 'com.recruit.project.recruit.controller.ApplicationController.updateStatus()', 'PUT', 1, 'hr001', 2, '/api/recruit/application/status', '127.0.0.1', '内网IP', '{"applicationId":3,"status":"2","remark":"产品经验丰富"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 4 DAY), 38);
INSERT INTO `sys_oper_log` VALUES (15, '面试管理', 2, 'com.recruit.project.recruit.controller.InterviewController.updateStatus()', 'PUT', 1, 'hr001', 2, '/api/recruit/interview/status', '127.0.0.1', '内网IP', '{"interviewId":1,"status":"1"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 4 DAY), 29);
INSERT INTO `sys_oper_log` VALUES (16, '用户管理', 1, 'com.recruit.project.system.controller.SysUserController.add()', 'POST', 1, 'admin', 1, '/api/system/user', '127.0.0.1', '内网IP', '{"userName":"hr002","nickName":"王芳","userType":"01","email":"wangfang@bytedance.com"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 4 DAY), 52);
INSERT INTO `sys_oper_log` VALUES (17, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'admin', 1, '/api/auth/login', '127.0.0.1', '内网IP', '{"userName":"admin"}', '{"code":200,"msg":"登录成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 3 DAY), 201);
INSERT INTO `sys_oper_log` VALUES (18, '面试反馈', 1, 'com.recruit.project.recruit.controller.InterviewController.submitFeedback()', 'POST', 1, 'hr003', 5, '/api/recruit/interview/feedback', '10.0.0.88', '内网IP', '{"interviewId":5,"score":5,"result":"1"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 3 DAY), 145);
INSERT INTO `sys_oper_log` VALUES (19, '投递管理', 2, 'com.recruit.project.recruit.controller.ApplicationController.updateStatus()', 'PUT', 1, 'hr003', 5, '/api/recruit/application/status', '10.0.0.88', '内网IP', '{"applicationId":6,"status":"4","remark":"非常优秀，已发offer"}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 2 DAY), 41);
INSERT INTO `sys_oper_log` VALUES (20, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'hr001', 2, '/api/auth/login', '192.168.1.101', '内网IP', '{"userName":"hr001"}', '{"code":200,"msg":"登录成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 1 DAY), 178);
INSERT INTO `sys_oper_log` VALUES (21, '职位管理', 2, 'com.recruit.project.recruit.controller.PositionController.edit()', 'PUT', 1, 'hr001', 2, '/api/recruit/position', '192.168.1.101', '内网IP', '{"positionId":1,"salaryRange":"20-35K","headcount":3}', '{"code":200,"msg":"操作成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 1 DAY), 67);
INSERT INTO `sys_oper_log` VALUES (22, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'seeker006', 10, '/api/auth/login', '192.168.1.108', '内网IP', '{"userName":"seeker006"}', '{"code":200,"msg":"登录成功"}', 0, '', NOW(), 156);
INSERT INTO `sys_oper_log` VALUES (23, '简历投递', 1, 'com.recruit.project.recruit.controller.ApplicationController.apply()', 'POST', 1, 'seeker006', 10, '/api/recruit/application', '192.168.1.108', '内网IP', '{"positionId":1,"resumeId":6}', '{"code":200,"msg":"操作成功"}', 0, '', NOW(), 89);
INSERT INTO `sys_oper_log` VALUES (24, '用户登录', 0, 'com.recruit.project.system.controller.AuthController.login()', 'POST', 1, 'admin', 1, '/api/auth/login', '127.0.0.1', '内网IP', '{"userName":"admin"}', '{"code":200,"msg":"登录成功"}', 0, '', NOW(), 167);
INSERT INTO `sys_oper_log` VALUES (25, '数据导出', 5, 'com.recruit.project.recruit.controller.StatisticsController.export()', 'GET', 1, 'admin', 1, '/api/recruit/statistics/export', '127.0.0.1', '内网IP', '{"type":"position"}', '{"code":200,"msg":"导出成功"}', 0, '', NOW(), 892);

-- =====================================================
-- 企业管理扩展数据（更多企业、职位数据）
-- =====================================================

-- 更多HR用户数据（密码: admin123）
INSERT INTO `sys_user` VALUES (11, 'hr004', '李娜', '01', 'lina@tencent.com', '13900000003', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '腾讯HR');
INSERT INTO `sys_user` VALUES (12, 'hr005', '陈明', '01', 'chenming@meituan.com', '13900000004', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '美团HR');
INSERT INTO `sys_user` VALUES (13, 'hr006', '周杰', '01', 'zhoujie@jd.com', '13900000005', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '京东HR');
INSERT INTO `sys_user` VALUES (14, 'hr007', '吴敏', '01', 'wumin@huawei.com', '13900000006', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '华为HR');
INSERT INTO `sys_user` VALUES (15, 'hr008', '郑伟', '01', 'zhengwei@xiaomi.com', '13900000007', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '小米HR');
INSERT INTO `sys_user` VALUES (16, 'hr009', '黄丽', '01', 'huangli@baidu.com', '13900000008', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '百度HR');
INSERT INTO `sys_user` VALUES (17, 'hr010', '林峰', '01', 'linfeng@didi.com', '13900000009', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', 'admin', NOW(), '', NULL, '滴滴HR');

-- HR用户角色关联
INSERT INTO `sys_user_role` VALUES (11, 2);
INSERT INTO `sys_user_role` VALUES (12, 2);
INSERT INTO `sys_user_role` VALUES (13, 2);
INSERT INTO `sys_user_role` VALUES (14, 2);
INSERT INTO `sys_user_role` VALUES (15, 2);
INSERT INTO `sys_user_role` VALUES (16, 2);
INSERT INTO `sys_user_role` VALUES (17, 2);

-- 更多企业数据
INSERT INTO `company_profile` VALUES (4, 11, '深圳市腾讯计算机系统有限公司', '腾讯', '互联网', '10000人以上', '已上市', '民营企业', '深圳市南山区科技园腾讯大厦', '深圳', '腾讯是一家世界领先的互联网科技公司，通过技术丰富互联网用户的生活。腾讯的战略目标是"连接一切"，提供社交平台与数字内容两大核心服务。', '', 'https://www.tencent.com', '李娜', '13900000003', 'hr@tencent.com', '91440300708461136T', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (5, 12, '北京三快科技有限公司', '美团', '本地生活', '10000人以上', '已上市', '民营企业', '北京市朝阳区望京东路6号望京国际研发园', '北京', '美团是中国领先的生活服务电子商务平台，致力于用科技连接消费者和商家，提供服务让大家吃得更好，生活更好。', '', 'https://www.meituan.com', '陈明', '13900000004', 'hr@meituan.com', '91110105678901234X', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (6, 13, '北京京东世纪贸易有限公司', '京东', '电子商务', '10000人以上', '已上市', '民营企业', '北京市大兴区亦庄经济技术开发区京东总部', '北京', '京东是中国领先的技术驱动型电商和零售基础设施服务商，致力于为消费者提供最佳购物体验。', '', 'https://www.jd.com', '周杰', '13900000005', 'hr@jd.com', '91110000802100433B', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (7, 14, '华为技术有限公司', '华为', '通信/硬件', '10000人以上', '未融资', '民营企业', '深圳市龙岗区坂田华为基地', '深圳', '华为是全球领先的ICT基础设施和智能终端提供商，致力于把数字世界带入每个人、每个家庭、每个组织，构建万物互联的智能世界。', '', 'https://www.huawei.com', '吴敏', '13900000006', 'hr@huawei.com', '91440300617765748C', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (8, 15, '小米科技有限责任公司', '小米', '智能硬件', '10000人以上', '已上市', '民营企业', '北京市海淀区清河中街68号华润五彩城', '北京', '小米是一家以手机、智能硬件和IoT平台为核心的互联网公司，致力于让全球每个人都能享受科技带来的美好生活。', '', 'https://www.mi.com', '郑伟', '13900000007', 'hr@xiaomi.com', '91110108551385082Q', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (9, 16, '北京百度网讯科技有限公司', '百度', '互联网/AI', '10000人以上', '已上市', '民营企业', '北京市海淀区上地十街10号百度大厦', '北京', '百度是全球最大的中文搜索引擎和最大的中文网站，致力于用科技让复杂的世界更简单，在人工智能领域持续发力。', '', 'https://www.baidu.com', '黄丽', '13900000008', 'hr@baidu.com', '91110000802129968H', '2', '0', '0', 'admin', NOW(), '', NULL);
INSERT INTO `company_profile` VALUES (10, 17, '北京小桔科技有限公司', '滴滴', '出行服务', '10000人以上', 'D轮及以上', '民营企业', '北京市海淀区东北旺西路8号中关村软件园', '北京', '滴滴出行是全球领先的移动出行平台，在全球多个国家和地区提供出租车召车、专车、快车、顺风车等多元化出行服务。', '', 'https://www.didiglobal.com', '林峰', '13900000009', 'hr@didi.com', '91110108MA003J8Y0N', '2', '0', '0', 'admin', NOW(), '', NULL);
-- 注：以下公司为展示数据，暂不关联具体HR用户（公司11-16已删除，避免user_id重复问题）

-- 更多职位数据
INSERT INTO `job_position` VALUES (11, 4, '后端开发工程师（Go）', '技术', '["Go","微服务","云原生"]', '30-50K', 30, 50, '深圳', '南山区腾讯大厦', '本科', '3-5年', '负责腾讯云相关产品的后端架构设计与开发，参与高并发、高可用系统的设计与实现。', '1. 本科及以上学历，计算机相关专业\n2. 3年以上Go语言开发经验\n3. 熟悉Docker、K8s等云原生技术\n4. 有分布式系统开发经验', '["六险二金","股票期权","免费班车","节日福利"]', 5, '1', 230, 18, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (12, 4, '游戏策划（王者荣耀）', '产品', '["游戏策划","数值策划","MOBA"]', '25-45K', 25, 45, '深圳', '南山区腾讯大厦', '本科', '2-5年', '参与王者荣耀游戏系统策划工作，负责游戏玩法设计、数值平衡调整等工作。', '1. 本科及以上学历\n2. 2年以上游戏策划经验\n3. 对MOBA游戏有深入理解\n4. 热爱游戏，有较高的游戏素养', '["六险二金","游戏分红","弹性工作"]', 3, '1', 450, 35, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (13, 5, '外卖配送算法工程师', '技术', '["算法","优化","调度系统"]', '35-55K', 35, 55, '北京', '望京美团总部', '硕士', '3-5年', '负责美团外卖配送系统的调度算法优化，提升骑手配送效率和用户体验。', '1. 硕士及以上学历，计算机/运筹学相关专业\n2. 熟悉组合优化、运筹学算法\n3. 有调度/路径规划经验优先', '["六险一金","期权","免费工作餐","健身房"]', 2, '1', 180, 12, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (14, 5, '商业分析师', '产品', '["数据分析","商业洞察","SQL"]', '20-35K', 20, 35, '北京', '望京美团总部', '本科', '1-3年', '负责美团到店业务的数据分析工作，产出业务洞察，支持商业决策。', '1. 本科及以上学历\n2. 1年以上数据分析经验\n3. 精通SQL，熟悉Python\n4. 有较强的逻辑思维和表达能力', '["六险一金","期权","免费工作餐"]', 4, '1', 120, 15, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (15, 6, '供应链产品经理', '产品', '["供应链","B端","仓储物流"]', '30-45K', 30, 45, '北京', '亦庄京东总部', '本科', '3-5年', '负责京东物流供应链产品的规划与设计，优化仓储、配送等环节的系统流程。', '1. 本科及以上学历\n2. 3年以上B端产品经验\n3. 有供应链/物流行业经验优先\n4. 良好的系统思维能力', '["六险一金","股票","购物优惠","班车"]', 2, '1', 95, 8, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (16, 6, '安全工程师', '技术', '["安全","渗透测试","风控"]', '25-40K', 25, 40, '北京', '亦庄京东总部', '本科', '2-4年', '负责京东平台的安全防护工作，包括安全审计、漏洞挖掘、风险预警等。', '1. 本科及以上学历，信息安全相关专业\n2. 熟悉Web安全、移动安全\n3. 有渗透测试经验\n4. 了解常见攻击手法和防护措施', '["六险一金","股票","购物优惠"]', 3, '1', 75, 6, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (17, 7, '5G通信工程师', '技术', '["5G","通信协议","无线网络"]', '30-50K', 30, 50, '深圳', '坂田华为基地', '硕士', '3-5年', '参与5G通信系统的研发工作，负责无线接入网协议栈的设计与实现。', '1. 硕士及以上学历，通信工程相关专业\n2. 熟悉LTE/5G协议\n3. 有通信设备研发经验优先\n4. 英语读写能力良好', '["五险一金","高额年终奖","住房补贴","海外派遣"]', 10, '1', 160, 14, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (18, 7, '云计算解决方案架构师', '技术', '["云计算","架构设计","华为云"]', '45-70K', 45, 70, '北京', '华为北京研究所', '本科', '5-10年', '负责华为云大客户的技术方案设计，提供端到端的云计算解决方案。', '1. 本科及以上学历\n2. 5年以上云计算相关经验\n3. 精通主流云平台架构\n4. 有大型项目交付经验', '["五险一金","高额年终奖","住房补贴"]', 5, '1', 200, 10, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (19, 8, 'IoT平台开发工程师', '技术', '["IoT","嵌入式","智能硬件"]', '25-40K', 25, 40, '北京', '五彩城小米总部', '本科', '2-4年', '负责小米IoT平台的后端开发工作，支持亿级智能设备的接入和管理。', '1. 本科及以上学历\n2. 2年以上后端开发经验\n3. 熟悉MQTT、CoAP等IoT协议\n4. 有智能硬件开发经验优先', '["六险一金","员工优惠","股票期权","弹性工作"]', 4, '1', 110, 9, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (20, 8, '手机产品经理', '产品', '["手机","硬件产品","用户体验"]', '30-50K', 30, 50, '北京', '五彩城小米总部', '本科', '3-5年', '负责小米手机产品的功能规划和用户体验设计，推动产品创新和迭代。', '1. 本科及以上学历\n2. 3年以上硬件产品经验\n3. 对手机市场有深入理解\n4. 优秀的跨部门协调能力', '["六险一金","员工优惠","股票期权"]', 2, '1', 180, 16, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (21, 9, 'NLP算法工程师', '技术', '["NLP","深度学习","BERT"]', '40-65K', 40, 65, '北京', '上地百度大厦', '硕士', '2-5年', '负责百度搜索、文心一言等产品的NLP算法研发，提升语义理解和生成能力。', '1. 硕士及以上学历，人工智能相关专业\n2. 熟悉Transformer、BERT等模型\n3. 有NLP项目经验\n4. 有顶会论文优先', '["六险一金","股票","免费三餐","健身房"]', 6, '1', 280, 22, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (22, 9, '自动驾驶感知算法工程师', '技术', '["自动驾驶","计算机视觉","3D感知"]', '50-80K', 50, 80, '北京', '上地百度大厦', '硕士', '3-5年', '负责Apollo自动驾驶感知模块的算法研发，包括3D目标检测、语义分割等。', '1. 硕士及以上学历，计算机视觉相关专业\n2. 熟悉点云处理、3D目标检测\n3. 有自动驾驶感知算法经验优先', '["六险一金","股票","免费三餐","年度旅游"]', 8, '1', 350, 25, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (23, 10, '出行安全产品经理', '产品', '["安全","风控","出行"]', '25-40K', 25, 40, '北京', '中关村软件园滴滴大厦', '本科', '2-4年', '负责滴滴出行安全相关产品的规划设计，保障司乘安全体验。', '1. 本科及以上学历\n2. 2年以上产品经验\n3. 有安全/风控产品经验优先\n4. 较强的责任心和安全意识', '["六险一金","期权","免费工作餐","健身补贴"]', 2, '1', 88, 7, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (24, 10, '地图数据工程师', '技术', '["地图","POI","数据处理"]', '20-35K', 20, 35, '北京', '中关村软件园滴滴大厦', '本科', '1-3年', '负责滴滴地图POI数据的采集、处理和质量保障工作。', '1. 本科及以上学历\n2. 熟悉GIS相关知识\n3. 有地图数据处理经验优先\n4. 对出行行业感兴趣', '["六险一金","期权","免费工作餐"]', 5, '1', 65, 5, NOW(), NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (25, 4, 'Unity游戏开发工程师', '技术', '["Unity","游戏开发","C#"]', '25-40K', 25, 40, '深圳', '南山区腾讯大厦', '本科', '2-4年', '负责腾讯游戏客户端开发工作。', '1. 本科及以上学历\n2. 2年以上Unity开发经验', '["六险二金","游戏分红"]', 3, '0', 0, 0, NULL, NULL, '0', 'admin', NOW(), '', NULL);
INSERT INTO `job_position` VALUES (26, 5, '骑手运营专员', '运营', '["运营","骑手管理"]', '8-12K', 8, 12, '北京', '望京美团总部', '大专', '1-2年', '负责骑手团队的日常运营管理。', '1. 大专及以上学历\n2. 有运营经验优先', '["五险一金","餐补"]', 10, '2', 45, 20, DATE_SUB(NOW(), INTERVAL 30 DAY), NULL, '0', 'admin', DATE_SUB(NOW(), INTERVAL 60 DAY), '', NULL);

-- 企业管理相关操作日志
INSERT INTO `sys_oper_log` VALUES (26, '企业管理', 5, 'com.recruit.project.recruit.controller.CompanyController.list()', 'GET', 1, 'admin', 1, '/api/recruit/company/list', '127.0.0.1', '内网IP', '{"pageNum":1,"pageSize":10}', '{"code":200,"msg":"查询成功"}', 0, '', NOW(), 45);
INSERT INTO `sys_oper_log` VALUES (27, '企业管理', 1, 'com.recruit.project.recruit.controller.CompanyController.verify()', 'PUT', 1, 'admin', 1, '/api/recruit/company/verify', '127.0.0.1', '内网IP', '{"companyId":4,"verifyStatus":"2"}', '{"code":200,"msg":"审核通过"}', 0, '', DATE_SUB(NOW(), INTERVAL 1 DAY), 38);
INSERT INTO `sys_oper_log` VALUES (28, '企业管理', 1, 'com.recruit.project.recruit.controller.CompanyController.verify()', 'PUT', 1, 'admin', 1, '/api/recruit/company/verify', '127.0.0.1', '内网IP', '{"companyId":5,"verifyStatus":"2"}', '{"code":200,"msg":"审核通过"}', 0, '', DATE_SUB(NOW(), INTERVAL 1 DAY), 42);
INSERT INTO `sys_oper_log` VALUES (29, '企业管理', 2, 'com.recruit.project.recruit.controller.CompanyController.edit()', 'PUT', 1, 'admin', 1, '/api/recruit/company', '127.0.0.1', '内网IP', '{"companyId":1,"scale":"500-999人"}', '{"code":200,"msg":"修改成功"}', 0, '', DATE_SUB(NOW(), INTERVAL 2 DAY), 55);
INSERT INTO `sys_oper_log` VALUES (30, '企业管理', 5, 'com.recruit.project.recruit.controller.CompanyController.export()', 'GET', 1, 'admin', 1, '/api/recruit/company/export', '127.0.0.1', '内网IP', '{}', '{"code":200,"msg":"导出成功"}', 0, '', NOW(), 320);

SET FOREIGN_KEY_CHECKS = 1;
