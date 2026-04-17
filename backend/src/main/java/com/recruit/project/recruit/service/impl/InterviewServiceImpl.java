package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.common.enums.ApplicationStatus;
import com.recruit.common.enums.InterviewStatus;
import com.recruit.project.recruit.domain.Interview;
import com.recruit.project.recruit.domain.InterviewFeedback;
import com.recruit.project.recruit.domain.JobApplication;
import com.recruit.project.recruit.mapper.InterviewFeedbackMapper;
import com.recruit.project.recruit.mapper.InterviewMapper;
import com.recruit.project.recruit.mapper.JobApplicationMapper;
import com.recruit.project.recruit.service.IInterviewService;
import com.recruit.project.system.service.ISysMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 面试服务实现
 *
 * @author Recruit
 */
@Service
public class InterviewServiceImpl extends ServiceImpl<InterviewMapper, Interview> implements IInterviewService {

    private static final Logger log = LoggerFactory.getLogger(InterviewServiceImpl.class);

    private final InterviewMapper interviewMapper;
    private final InterviewFeedbackMapper feedbackMapper;
    private final JobApplicationMapper applicationMapper;
    private final ISysMessageService messageService;

    public InterviewServiceImpl(InterviewMapper interviewMapper, InterviewFeedbackMapper feedbackMapper,
                                 JobApplicationMapper applicationMapper, ISysMessageService messageService) {
        this.interviewMapper = interviewMapper;
        this.feedbackMapper = feedbackMapper;
        this.applicationMapper = applicationMapper;
        this.messageService = messageService;
    }

    @Override
    public List<Interview> selectInterviewList(Long companyId, String status) {
        return interviewMapper.selectInterviewList(companyId, status);
    }

    @Override
    public Interview selectInterviewById(Long interviewId) {
        return interviewMapper.selectInterviewById(interviewId);
    }

    @Override
    public List<Interview> selectByApplicationId(Long applicationId) {
        return interviewMapper.selectByApplicationId(applicationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int arrangeInterview(Interview interview) {
        // 确定面试轮次
        List<Interview> existing = selectByApplicationId(interview.getApplicationId());
        interview.setRound(existing.size() + 1);
        interview.setStatus(InterviewStatus.PENDING.getCode());
        interview.setDelFlag("0");

        int result = interviewMapper.insert(interview);

        // 更新投递状态为面试邀请
        JobApplication application = new JobApplication();
        application.setApplicationId(interview.getApplicationId());
        application.setStatus(ApplicationStatus.INTERVIEW_INVITED.getCode());
        applicationMapper.updateById(application);

        // 发送面试通知
        JobApplication detail = applicationMapper.selectApplicationById(interview.getApplicationId());
        if (detail != null && detail.getSeeker() != null) {
            String timeStr = interview.getInterviewTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            messageService.sendInterviewNotice(
                    detail.getSeeker().getUserId(),
                    "面试邀请",
                    String.format("恭喜！您收到「%s」的面试邀请，面试时间：%s，地点：%s",
                            detail.getPosition().getTitle(), timeStr, interview.getLocation()),
                    interview.getInterviewId()
            );
        }

        log.info("安排面试: applicationId={}, round={}", interview.getApplicationId(), interview.getRound());
        return result;
    }

    @Override
    public int updateInterview(Interview interview) {
        log.info("更新面试信息: {}", interview.getInterviewId());
        return interviewMapper.updateById(interview);
    }

    @Override
    public int updateInterviewStatus(Long interviewId, String status) {
        Interview interview = new Interview();
        interview.setInterviewId(interviewId);
        interview.setStatus(status);
        log.info("更新面试状态: interviewId={}, status={}", interviewId, status);
        return interviewMapper.updateById(interview);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitFeedback(InterviewFeedback feedback) {
        feedback.setSubmitTime(LocalDateTime.now());
        feedback.setDelFlag("0");

        // 检查是否已有反馈
        InterviewFeedback existing = feedbackMapper.selectByInterviewId(feedback.getInterviewId());
        int result;
        if (existing != null) {
            feedback.setFeedbackId(existing.getFeedbackId());
            result = feedbackMapper.updateById(feedback);
        } else {
            result = feedbackMapper.insert(feedback);
        }

        // 更新面试状态为已完成
        Interview interview = new Interview();
        interview.setInterviewId(feedback.getInterviewId());
        interview.setStatus(InterviewStatus.COMPLETED.getCode());
        interviewMapper.updateById(interview);

        log.info("提交面试反馈: interviewId={}", feedback.getInterviewId());
        return result;
    }

    @Override
    public InterviewFeedback selectFeedbackByInterviewId(Long interviewId) {
        return feedbackMapper.selectByInterviewId(interviewId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int handleResult(Long applicationId, String result) {
        String status = "1".equals(result) ? ApplicationStatus.HIRED.getCode() : ApplicationStatus.REJECTED.getCode();

        JobApplication application = new JobApplication();
        application.setApplicationId(applicationId);
        application.setStatus(status);
        int rows = applicationMapper.updateById(application);

        // 发送通知
        JobApplication detail = applicationMapper.selectApplicationById(applicationId);
        if (detail != null && detail.getSeeker() != null) {
            String title = "1".equals(result) ? "录用通知" : "面试结果通知";
            String content = "1".equals(result)
                    ? String.format("恭喜！您已被「%s」录用，请注意查收后续入职通知", detail.getPosition().getTitle())
                    : String.format("感谢您对「%s」的关注，您本次申请未能通过，期待下次合作", detail.getPosition().getTitle());
            messageService.sendApplicationNotice(detail.getSeeker().getUserId(), title, content, applicationId);
        }

        log.info("处理录用结果: applicationId={}, result={}", applicationId, result);
        return rows;
    }
}
