package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.recruit.common.core.domain.BaseEntity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 面试反馈表 interview_feedback
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("interview_feedback")
public class InterviewFeedback extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 反馈ID */
    @TableId(type = IdType.AUTO)
    private Long feedbackId;

    /** 面试ID */
    @NotNull(message = "面试ID不能为空")
    private Long interviewId;

    /** 评分（1-5分） */
    @Min(value = 1, message = "评分最小为1")
    @Max(value = 5, message = "评分最大为5")
    private Integer score;

    /** 专业能力评分 */
    private Integer professionalScore;

    /** 沟通能力评分 */
    private Integer communicationScore;

    /** 团队协作评分 */
    private Integer teamworkScore;

    /** 综合评价 */
    private String evaluation;

    /** 优点 */
    private String strengths;

    /** 不足 */
    private String weaknesses;

    /** 面试结果（0待定 1通过 2不通过） */
    private String result;

    /** 是否推荐录用（0否 1是） */
    private String recommend;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitTime;
}
