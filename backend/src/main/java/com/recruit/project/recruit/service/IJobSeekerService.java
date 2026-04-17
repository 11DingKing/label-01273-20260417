package com.recruit.project.recruit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.recruit.domain.JobSeekerProfile;

/**
 * 求职者服务接口
 *
 * @author Recruit
 */
public interface IJobSeekerService extends IService<JobSeekerProfile> {

    /**
     * 根据用户ID查询求职者
     */
    JobSeekerProfile selectByUserId(Long userId);

    /**
     * 新增求职者资料
     */
    int insertProfile(JobSeekerProfile profile);

    /**
     * 修改求职者资料
     */
    int updateProfile(JobSeekerProfile profile);

    /**
     * 获取或创建求职者资料
     */
    JobSeekerProfile getOrCreateProfile(Long userId);
}
