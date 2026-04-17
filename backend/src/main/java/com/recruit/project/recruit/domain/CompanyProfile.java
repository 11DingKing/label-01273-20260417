package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.recruit.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 企业信息表 company_profile
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("company_profile")
public class CompanyProfile extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 企业ID */
    @TableId(type = IdType.AUTO)
    private Long companyId;

    /** 关联用户ID */
    private Long userId;

    /** 企业名称 */
    @NotBlank(message = "企业名称不能为空")
    @Size(max = 100, message = "企业名称长度不能超过100个字符")
    private String companyName;

    /** 企业简称 */
    @Size(max = 50, message = "企业简称长度不能超过50个字符")
    private String shortName;

    /** 所属行业 */
    private String industry;

    /** 企业规模 */
    private String scale;

    /** 融资阶段 */
    private String financingStage;

    /** 企业性质 */
    private String companyType;

    /** 企业地址 */
    @Size(max = 200, message = "企业地址长度不能超过200个字符")
    private String address;

    /** 所在城市 */
    private String city;

    /** 企业简介 */
    private String description;

    /** 企业logo */
    private String logoUrl;

    /** 企业官网 */
    private String website;

    /** 联系人 */
    private String contactPerson;

    /** 联系电话 */
    private String contactPhone;

    /** 联系邮箱 */
    private String contactEmail;

    /** 营业执照号 */
    private String licenseNo;

    /** 认证状态（0未认证 1认证中 2已认证 3认证失败） */
    private String verifyStatus;

    /** 状态（0正常 1停用） */
    private String status;
}
