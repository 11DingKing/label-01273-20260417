package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.recruit.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 职位表 job_position
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_position")
public class JobPosition extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 职位ID */
    @TableId(type = IdType.AUTO)
    private Long positionId;

    /** 企业ID */
    private Long companyId;

    /** 职位名称 */
    @NotBlank(message = "职位名称不能为空")
    @Size(max = 100, message = "职位名称长度不能超过100个字符")
    private String title;

    /** 职位类别 */
    private String category;

    /** 职位标签（JSON数组） */
    private String tags;

    /** 薪资范围 */
    private String salaryRange;

    /** 薪资最小值（K） */
    private Integer salaryMin;

    /** 薪资最大值（K） */
    private Integer salaryMax;

    /** 工作城市 */
    @NotBlank(message = "工作城市不能为空")
    private String city;

    /** 工作地址 */
    private String address;

    /** 学历要求 */
    private String educationReq;

    /** 经验要求 */
    private String experienceReq;

    /** 职位描述 */
    private String description;

    /** 任职要求 */
    private String requirements;

    /** 职位福利（JSON数组） */
    private String benefits;

    /** 招聘人数 */
    private Integer headcount;

    /** 职位状态（0草稿 1已发布 2已下架 3已关闭） */
    private String status;

    /** 浏览次数 */
    private Integer viewCount;

    /** 投递数量 */
    private Integer applyCount;

    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadline;

    /** 企业信息（关联查询） */
    @TableField(exist = false)
    private CompanyProfile company;
}
