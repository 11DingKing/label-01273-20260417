package com.recruit.project.recruit.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.recruit.domain.JobApplication;

import java.util.List;

/**
 * 职位申请服务接口
 *
 * @author Recruit
 */
public interface IApplicationService extends IService<JobApplication> {

    /**
     * 查询求职者投递列表
     */
    List<JobApplication> selectBySeekerIdList(Long seekerId, String status);

    /**
     * 分页查询企业收到的投递
     */
    IPage<JobApplication> selectByPositionPage(Page<JobApplication> page, Long companyId, Long positionId, String status);

    /**
     * 查询投递详情
     */
    JobApplication selectApplicationById(Long applicationId);

    /**
     * 投递简历
     */
    int applyPosition(Long positionId, Long seekerId, Long resumeId);

    /**
     * 更新投递状态
     */
    int updateApplicationStatus(Long applicationId, String status, String remark);

    /**
     * 收藏/取消收藏
     */
    int toggleCollect(Long applicationId, boolean collected);

    /**
     * 检查是否已投递
     */
    boolean checkApplied(Long positionId, Long seekerId);

    /**
     * 统计投递数量
     */
    int countByPositionId(Long positionId);
}
