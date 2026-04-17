package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.recruit.domain.JobSeekerProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 求职者信息数据层
 *
 * @author Recruit
 */
@Mapper
public interface JobSeekerProfileMapper extends BaseMapper<JobSeekerProfile> {

    /**
     * 根据用户ID查询求职者
     */
    @Select("SELECT * FROM job_seeker_profile WHERE user_id = #{userId} AND del_flag = '0'")
    JobSeekerProfile selectByUserId(@Param("userId") Long userId);
}
