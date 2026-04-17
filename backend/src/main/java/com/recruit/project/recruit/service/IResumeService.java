package com.recruit.project.recruit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.recruit.domain.Resume;

import java.util.List;

/**
 * 简历服务接口
 *
 * @author Recruit
 */
public interface IResumeService extends IService<Resume> {

    /**
     * 查询求职者简历列表
     */
    List<Resume> selectResumeBySeekerIdList(Long seekerId);

    /**
     * 查询简历详情
     */
    Resume selectResumeById(Long resumeId);

    /**
     * 查询默认简历
     */
    Resume selectDefaultResume(Long seekerId);

    /**
     * 新增简历
     */
    int insertResume(Resume resume);

    /**
     * 修改简历
     */
    int updateResume(Resume resume);

    /**
     * 设置默认简历
     */
    int setDefaultResume(Long seekerId, Long resumeId);

    /**
     * 删除简历
     */
    int deleteResumeByIds(Long[] resumeIds);
}
