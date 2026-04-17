package com.recruit.project.recruit.domain;

import com.baomidou.mybatisplus.annotation.IdType;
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
 * 简历表 resume
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resume")
public class Resume extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 简历ID */
    @TableId(type = IdType.AUTO)
    private Long resumeId;

    /** 求职者ID */
    private Long seekerId;

    /** 简历标题 */
    @NotBlank(message = "简历标题不能为空")
    @Size(max = 100, message = "简历标题长度不能超过100个字符")
    private String title;

    /** 简历内容（JSON格式存储完整简历） */
    private String content;

    /** 简历文件URL（附件简历） */
    private String fileUrl;

    /** 文件名 */
    private String fileName;

    /** 是否默认简历（0否 1是） */
    private String isDefault;

    /** 是否公开（0否 1是） */
    private String isPublic;

    /** 简历完整度（百分比） */
    private Integer completeness;

    /** 最后更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUpdateTime;

    /** 状态（0正常 1停用） */
    private String status;
}
