package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.recruit.common.core.domain.BaseEntity;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDate;

/**
 * 求职者信息表 job_seeker_profile
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_seeker_profile")
public class JobSeekerProfile extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 求职者ID */
    @TableId(type = IdType.AUTO)
    private Long seekerId;

    /** 关联用户ID */
    private Long userId;

    /** 真实姓名 */
    @Size(max = 30, message = "姓名长度不能超过30个字符")
    private String realName;

    /** 性别（0男 1女 2未知） */
    private String gender;

    /** 出生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    /** 最高学历 */
    private String education;

    /** 工作年限 */
    private Integer workYears;

    /** 当前所在城市 */
    private String currentCity;

    /** 期望城市 */
    private String expectedCity;

    /** 期望薪资（范围） */
    private String expectedSalary;

    /** 期望职位 */
    private String expectedPosition;

    /** 期望行业 */
    private String expectedIndustry;

    /** 求职状态（0离职随时到岗 1在职考虑机会 2在职不考虑 3应届毕业生） */
    private String jobStatus;

    /** 个人优势/自我介绍 */
    private String selfIntro;

    /** 手机号 */
    @Size(max = 11, message = "手机号长度不能超过11个字符")
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像 */
    private String avatar;

    /** 个人主页/作品集链接 */
    private String portfolioUrl;

    /** 状态（0正常 1停用） */
    private String status;
}
