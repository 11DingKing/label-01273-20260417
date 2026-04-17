package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.recruit.domain.Interview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 面试数据层
 *
 * @author Recruit
 */
@Mapper
public interface InterviewMapper extends BaseMapper<Interview> {

    /**
     * 查询面试列表（带申请信息）
     */
    List<Interview> selectInterviewList(@Param("companyId") Long companyId, @Param("status") String status);

    /**
     * 查询面试详情
     */
    Interview selectInterviewById(@Param("interviewId") Long interviewId);

    /**
     * 根据申请ID查询面试列表
     */
    @Select("SELECT * FROM interview WHERE application_id = #{applicationId} AND del_flag = '0' ORDER BY round ASC")
    List<Interview> selectByApplicationId(@Param("applicationId") Long applicationId);

    /**
     * 统计企业面试数量
     */
    @Select("SELECT COUNT(*) FROM interview i " +
            "INNER JOIN job_application a ON i.application_id = a.application_id " +
            "INNER JOIN job_position p ON a.position_id = p.position_id " +
            "WHERE p.company_id = #{companyId} AND i.status = #{status} AND i.del_flag = '0'")
    int countByStatus(@Param("companyId") Long companyId, @Param("status") String status);

    /**
     * 统计全局面试数量（管理员使用）
     */
    @Select("SELECT COUNT(*) FROM interview WHERE status = #{status} AND del_flag = '0'")
    int countGlobalByStatus(@Param("status") String status);
}
