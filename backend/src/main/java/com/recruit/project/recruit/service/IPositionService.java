package com.recruit.project.recruit.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.recruit.domain.JobPosition;

import java.util.List;

/**
 * 职位服务接口
 *
 * @author Recruit
 */
public interface IPositionService extends IService<JobPosition> {

    /**
     * 查询职位列表
     */
    List<JobPosition> selectPositionList(JobPosition position);

    /**
     * 查询企业职位列表
     */
    List<JobPosition> selectPositionListByCompanyId(Long companyId);

    /**
     * 搜索职位（公开接口）
     */
    IPage<JobPosition> searchPositions(Page<JobPosition> page, JobPosition query, String orderBy);

    /**
     * 查询职位详情
     */
    JobPosition selectPositionById(Long positionId);

    /**
     * 发布职位
     */
    int publishPosition(JobPosition position);

    /**
     * 修改职位
     */
    int updatePosition(JobPosition position);

    /**
     * 修改职位状态
     */
    int updatePositionStatus(Long positionId, String status);

    /**
     * 删除职位
     */
    int deletePositionByIds(Long[] positionIds);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long positionId);
}
