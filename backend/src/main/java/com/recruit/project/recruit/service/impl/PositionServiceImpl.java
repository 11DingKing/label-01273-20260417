package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.common.enums.PositionStatus;
import com.recruit.project.recruit.domain.JobPosition;
import com.recruit.project.recruit.mapper.JobPositionMapper;
import com.recruit.project.recruit.service.IPositionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 职位服务实现
 *
 * @author Recruit
 */
@Service
public class PositionServiceImpl extends ServiceImpl<JobPositionMapper, JobPosition> implements IPositionService {

    private static final Logger log = LoggerFactory.getLogger(PositionServiceImpl.class);

    private final JobPositionMapper positionMapper;

    public PositionServiceImpl(JobPositionMapper positionMapper) {
        this.positionMapper = positionMapper;
    }

    @Override
    public List<JobPosition> selectPositionList(JobPosition position) {
        return positionMapper.selectPositionList(position);
    }

    @Override
    public List<JobPosition> selectPositionListByCompanyId(Long companyId) {
        LambdaQueryWrapper<JobPosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JobPosition::getCompanyId, companyId)
                .eq(JobPosition::getDelFlag, "0")
                .orderByDesc(JobPosition::getCreateTime);
        return positionMapper.selectList(wrapper);
    }

    @Override
    public IPage<JobPosition> searchPositions(Page<JobPosition> page, JobPosition query, String orderBy) {
        return positionMapper.searchPositions(page, query, orderBy);
    }

    @Override
    public JobPosition selectPositionById(Long positionId) {
        return positionMapper.selectPositionById(positionId);
    }

    @Override
    public int publishPosition(JobPosition position) {
        position.setStatus(PositionStatus.PUBLISHED.getCode());
        position.setPublishTime(LocalDateTime.now());
        position.setViewCount(0);
        position.setApplyCount(0);
        position.setDelFlag("0");
        log.info("发布职位: {}", position.getTitle());
        return positionMapper.insert(position);
    }

    @Override
    public int updatePosition(JobPosition position) {
        log.info("更新职位: {}", position.getPositionId());
        return positionMapper.updateById(position);
    }

    @Override
    public int updatePositionStatus(Long positionId, String status) {
        JobPosition position = new JobPosition();
        position.setPositionId(positionId);
        position.setStatus(status);
        if (PositionStatus.PUBLISHED.getCode().equals(status)) {
            position.setPublishTime(LocalDateTime.now());
        }
        log.info("修改职位状态: positionId={}, status={}", positionId, status);
        return positionMapper.updateById(position);
    }

    @Override
    public int deletePositionByIds(Long[] positionIds) {
        log.info("删除职位: {}", (Object) positionIds);
        return positionMapper.deleteBatchIds(List.of(positionIds));
    }

    @Override
    @Async
    public void incrementViewCount(Long positionId) {
        positionMapper.incrementViewCount(positionId);
    }
}
