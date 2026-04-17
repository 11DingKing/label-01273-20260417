package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.project.recruit.domain.JobApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 职位申请数据层
 *
 * @author Recruit
 */
@Mapper
public interface JobApplicationMapper extends BaseMapper<JobApplication> {

    /**
     * 查询求职者的投递列表
     */
    List<JobApplication> selectBySeekerIdList(@Param("seekerId") Long seekerId, @Param("status") String status);

    /**
     * 分页查询职位的投递列表（HR端）
     */
    IPage<JobApplication> selectByPositionPage(Page<JobApplication> page, 
                                                @Param("companyId") Long companyId,
                                                @Param("positionId") Long positionId,
                                                @Param("status") String status);

    /**
     * 查询投递详情
     */
    JobApplication selectApplicationById(@Param("applicationId") Long applicationId);

    /**
     * 检查是否已投递
     */
    @Select("SELECT COUNT(*) FROM job_application WHERE position_id = #{positionId} AND seeker_id = #{seekerId} AND del_flag = '0'")
    int checkApplied(@Param("positionId") Long positionId, @Param("seekerId") Long seekerId);

    /**
     * 统计职位投递数
     */
    @Select("SELECT COUNT(*) FROM job_application WHERE position_id = #{positionId} AND del_flag = '0'")
    int countByPositionId(@Param("positionId") Long positionId);

    /**
     * 统计状态数量
     */
    @Select("SELECT COUNT(*) FROM job_application a " +
            "INNER JOIN job_position p ON a.position_id = p.position_id " +
            "WHERE p.company_id = #{companyId} AND a.status = #{status} AND a.del_flag = '0'")
    int countByStatus(@Param("companyId") Long companyId, @Param("status") String status);
}
