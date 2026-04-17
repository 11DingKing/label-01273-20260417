package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.project.recruit.domain.JobSeekerProfile;
import com.recruit.project.recruit.mapper.JobSeekerProfileMapper;
import com.recruit.project.recruit.service.IJobSeekerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 求职者服务实现
 *
 * @author Recruit
 */
@Service
public class JobSeekerServiceImpl extends ServiceImpl<JobSeekerProfileMapper, JobSeekerProfile> implements IJobSeekerService {

    private static final Logger log = LoggerFactory.getLogger(JobSeekerServiceImpl.class);

    private final JobSeekerProfileMapper seekerMapper;

    public JobSeekerServiceImpl(JobSeekerProfileMapper seekerMapper) {
        this.seekerMapper = seekerMapper;
    }

    @Override
    public JobSeekerProfile selectByUserId(Long userId) {
        return seekerMapper.selectByUserId(userId);
    }

    @Override
    public int insertProfile(JobSeekerProfile profile) {
        profile.setStatus("0");
        profile.setDelFlag("0");
        return seekerMapper.insert(profile);
    }

    @Override
    public int updateProfile(JobSeekerProfile profile) {
        log.info("更新求职者资料: {}", profile.getSeekerId());
        return seekerMapper.updateById(profile);
    }

    @Override
    public JobSeekerProfile getOrCreateProfile(Long userId) {
        if (userId == null) {
            log.error("getOrCreateProfile: userId 不能为空");
            return null;
        }
        JobSeekerProfile profile = selectByUserId(userId);
        if (profile == null) {
            profile = new JobSeekerProfile();
            profile.setUserId(userId);
            int result = insertProfile(profile);
            if (result > 0) {
                log.info("创建求职者资料: userId={}, seekerId={}", userId, profile.getSeekerId());
                // 重新查询以确保获取完整的profile信息（包括自动生成的ID）
                if (profile.getSeekerId() == null) {
                    profile = selectByUserId(userId);
                }
            } else {
                log.error("创建求职者资料失败: userId={}", userId);
                // 再次尝试查询，可能是并发创建
                profile = selectByUserId(userId);
            }
        }
        return profile;
    }
}
