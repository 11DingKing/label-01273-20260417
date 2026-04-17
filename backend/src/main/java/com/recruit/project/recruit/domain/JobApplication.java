package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.recruit.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 职位申请/投递表 job_application
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_application")
public class JobApplication extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 申请ID */
    @TableId(type = IdType.AUTO)
    private Long applicationId;

    /** 职位ID */
    private Long positionId;

    /** 求职者ID */
    private Long seekerId;

    /** 简历ID */
    private Long resumeId;

    /** 投递状态（0待处理 1初筛通过 2面试邀请 3面试中 4已录用 5不合适） */
    private String status;

    /** 投递时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    /** HR备注 */
    private String hrRemark;

    /** 是否收藏（0否 1是） */
    private String isCollected;

    /** 收藏时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime collectTime;

    /** 求职者信息（关联查询） */
    @TableField(exist = false)
    private JobSeekerProfile seeker;

    /** 职位信息（关联查询） */
    @TableField(exist = false)
    private JobPosition position;

    /** 简历信息（关联查询） */
    @TableField(exist = false)
    private Resume resume;
}
