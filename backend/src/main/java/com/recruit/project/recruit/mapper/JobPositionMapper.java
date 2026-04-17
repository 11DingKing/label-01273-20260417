package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.project.recruit.domain.JobPosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 职位数据层
 *
 * @author Recruit
 */
@Mapper
public interface JobPositionMapper extends BaseMapper<JobPosition> {

    /**
     * 查询职位列表（带企业信息）
     */
    List<JobPosition> selectPositionList(JobPosition position);

    /**
     * 分页搜索职位（公开接口）
     */
    IPage<JobPosition> searchPositions(Page<JobPosition> page, @Param("query") JobPosition query, @Param("orderBy") String orderBy);

    /**
     * 查询职位详情（带企业信息）
     */
    JobPosition selectPositionById(@Param("positionId") Long positionId);

    /**
     * 增加浏览次数
     */
    @Update("UPDATE job_position SET view_count = view_count + 1 WHERE position_id = #{positionId}")
    int incrementViewCount(@Param("positionId") Long positionId);

    /**
     * 增加投递数量
     */
    @Update("UPDATE job_position SET apply_count = apply_count + 1 WHERE position_id = #{positionId}")
    int incrementApplyCount(@Param("positionId") Long positionId);
}
