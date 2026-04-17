package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.common.enums.ApplicationStatus;
import com.recruit.common.exception.ServiceException;
import com.recruit.project.recruit.domain.JobApplication;
import com.recruit.project.recruit.domain.JobPosition;
import com.recruit.project.recruit.mapper.JobApplicationMapper;
import com.recruit.project.recruit.mapper.JobPositionMapper;
import com.recruit.project.recruit.service.IApplicationService;
import com.recruit.project.recruit.service.IJobSeekerService;
import com.recruit.project.system.service.ISysMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 职位申请服务实现
 *
 * @author Recruit
 */
@Service
public class ApplicationServiceImpl extends ServiceImpl<JobApplicationMapper, JobApplication> implements IApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ApplicationServiceImpl.class);

    private final JobApplicationMapper applicationMapper;
    private final JobPositionMapper positionMapper;
    private final IJobSeekerService seekerService;
    private final ISysMessageService messageService;

    public ApplicationServiceImpl(JobApplicationMapper applicationMapper, JobPositionMapper positionMapper,
                                   IJobSeekerService seekerService, ISysMessageService messageService) {
        this.applicationMapper = applicationMapper;
        this.positionMapper = positionMapper;
        this.seekerService = seekerService;
        this.messageService = messageService;
    }

    @Override
    public List<JobApplication> selectBySeekerIdList(Long seekerId, String status) {
        return applicationMapper.selectBySeekerIdList(seekerId, status);
    }

    @Override
    public IPage<JobApplication> selectByPositionPage(Page<JobApplication> page, Long companyId, Long positionId, String status) {
        return applicationMapper.selectByPositionPage(page, companyId, positionId, status);
    }

    @Override
    public JobApplication selectApplicationById(Long applicationId) {
        return applicationMapper.selectApplicationById(applicationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int applyPosition(Long positionId, Long seekerId, Long resumeId) {
        // 检查是否已投递
        if (checkApplied(positionId, seekerId)) {
            throw new ServiceException("您已投递过该职位，请勿重复投递");
        }

        // 检查职位状态
        JobPosition position = positionMapper.selectById(positionId);
        if (position == null || !"1".equals(position.getStatus())) {
            throw new ServiceException("该职位已关闭或不存在");
        }

        // 创建投递记录
        JobApplication application = new JobApplication();
        application.setPositionId(positionId);
        application.setSeekerId(seekerId);
        application.setResumeId(resumeId);
        application.setStatus(ApplicationStatus.PENDING.getCode());
        application.setApplyTime(LocalDateTime.now());
        application.setIsCollected("0");
        application.setDelFlag("0");

        int result = applicationMapper.insert(application);

        // 增加投递数量
        positionMapper.incrementApplyCount(positionId);

        log.info("简历投递成功: positionId={}, seekerId={}", positionId, seekerId);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateApplicationStatus(Long applicationId, String status, String remark) {
        JobApplication application = new JobApplication();
        application.setApplicationId(applicationId);
        application.setStatus(status);
        application.setHrRemark(remark);

        int result = applicationMapper.updateById(application);

        // 发送通知给求职者
        JobApplication detail = applicationMapper.selectApplicationById(applicationId);
        if (detail != null && detail.getSeeker() != null && detail.getPosition() != null) {
            ApplicationStatus appStatus = ApplicationStatus.fromCode(status);
            String statusText = appStatus != null ? appStatus.getInfo() : "状态更新";
            messageService.sendApplicationNotice(
                    detail.getSeeker().getUserId(),
                    "投递状态更新",
                    String.format("您投递的「%s」职位状态已更新为：%s", detail.getPosition().getTitle(), statusText),
                    applicationId
            );
        }

        log.info("更新投递状态: applicationId={}, status={}", applicationId, status);
        return result;
    }

    @Override
    public int toggleCollect(Long applicationId, boolean collected) {
        JobApplication application = new JobApplication();
        application.setApplicationId(applicationId);
        application.setIsCollected(collected ? "1" : "0");
        application.setCollectTime(collected ? LocalDateTime.now() : null);
        return applicationMapper.updateById(application);
    }

    @Override
    public boolean checkApplied(Long positionId, Long seekerId) {
        return applicationMapper.checkApplied(positionId, seekerId) > 0;
    }

    @Override
    public int countByPositionId(Long positionId) {
        return applicationMapper.countByPositionId(positionId);
    }
}
