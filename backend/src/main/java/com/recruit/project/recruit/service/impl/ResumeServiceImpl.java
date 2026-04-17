package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.project.recruit.domain.Resume;
import com.recruit.project.recruit.mapper.ResumeMapper;
import com.recruit.project.recruit.service.IResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 简历服务实现
 *
 * @author Recruit
 */
@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements IResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeServiceImpl.class);

    private final ResumeMapper resumeMapper;

    public ResumeServiceImpl(ResumeMapper resumeMapper) {
        this.resumeMapper = resumeMapper;
    }

    @Override
    public List<Resume> selectResumeBySeekerIdList(Long seekerId) {
        return resumeMapper.selectBySeekerIdList(seekerId);
    }

    @Override
    public Resume selectResumeById(Long resumeId) {
        return resumeMapper.selectById(resumeId);
    }

    @Override
    public Resume selectDefaultResume(Long seekerId) {
        return resumeMapper.selectDefaultResume(seekerId);
    }

    @Override
    public int insertResume(Resume resume) {
        resume.setLastUpdateTime(LocalDateTime.now());
        resume.setStatus("0");
        resume.setDelFlag("0");
        // 如果是第一份简历，设为默认
        List<Resume> existing = selectResumeBySeekerIdList(resume.getSeekerId());
        if (existing.isEmpty()) {
            resume.setIsDefault("1");
        } else if (resume.getIsDefault() == null) {
            resume.setIsDefault("0");
        }
        log.info("创建简历: {}", resume.getTitle());
        return resumeMapper.insert(resume);
    }

    @Override
    public int updateResume(Resume resume) {
        resume.setLastUpdateTime(LocalDateTime.now());
        log.info("更新简历: {}", resume.getResumeId());
        return resumeMapper.updateById(resume);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int setDefaultResume(Long seekerId, Long resumeId) {
        // 清除其他默认标记
        resumeMapper.clearDefaultFlag(seekerId);
        // 设置新的默认
        Resume resume = new Resume();
        resume.setResumeId(resumeId);
        resume.setIsDefault("1");
        log.info("设置默认简历: seekerId={}, resumeId={}", seekerId, resumeId);
        return resumeMapper.updateById(resume);
    }

    @Override
    public int deleteResumeByIds(Long[] resumeIds) {
        log.info("删除简历: {}", (Object) resumeIds);
        return resumeMapper.deleteBatchIds(List.of(resumeIds));
    }
}
