package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.recruit.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 面试表 interview
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("interview")
public class Interview extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 面试ID */
    @TableId(type = IdType.AUTO)
    private Long interviewId;

    /** 申请ID */
    @NotNull(message = "申请ID不能为空")
    private Long applicationId;

    /** 面试时间 */
    @NotNull(message = "面试时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interviewTime;

    /** 面试地点 */
    private String location;

    /** 面试官 */
    private String interviewer;

    /** 面试联系方式 */
    private String contactInfo;

    /** 面试类型（0现场面试 1视频面试 2电话面试） */
    private String interviewType;

    /** 面试轮次 */
    private Integer round;

    /** 面试状态（0待确认 1已确认 2进行中 3已完成 4已取消） */
    private String status;

    /** 面试备注 */
    @TableField(exist = true)
    private String remark;

    /** 申请信息（关联查询） */
    @TableField(exist = false)
    private JobApplication application;
}
