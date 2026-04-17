package com.recruit.project.recruit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.recruit.domain.Interview;
import com.recruit.project.recruit.domain.InterviewFeedback;

import java.util.List;

/**
 * 面试服务接口
 *
 * @author Recruit
 */
public interface IInterviewService extends IService<Interview> {

    /**
     * 查询面试列表
     */
    List<Interview> selectInterviewList(Long companyId, String status);

    /**
     * 查询面试详情
     */
    Interview selectInterviewById(Long interviewId);

    /**
     * 根据申请ID查询面试列表
     */
    List<Interview> selectByApplicationId(Long applicationId);

    /**
     * 安排面试
     */
    int arrangeInterview(Interview interview);

    /**
     * 修改面试信息
     */
    int updateInterview(Interview interview);

    /**
     * 更新面试状态
     */
    int updateInterviewStatus(Long interviewId, String status);

    /**
     * 提交面试反馈
     */
    int submitFeedback(InterviewFeedback feedback);

    /**
     * 查询面试反馈
     */
    InterviewFeedback selectFeedbackByInterviewId(Long interviewId);

    /**
     * 录用/不录用
     */
    int handleResult(Long applicationId, String result);
}
