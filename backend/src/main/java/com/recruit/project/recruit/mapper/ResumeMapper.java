package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.recruit.domain.Resume;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 简历数据层
 *
 * @author Recruit
 */
@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {

    /**
     * 根据求职者ID查询简历列表
     */
    @Select("SELECT * FROM resume WHERE seeker_id = #{seekerId} AND del_flag = '0' ORDER BY is_default DESC, update_time DESC")
    List<Resume> selectBySeekerIdList(@Param("seekerId") Long seekerId);

    /**
     * 查询默认简历
     */
    @Select("SELECT * FROM resume WHERE seeker_id = #{seekerId} AND is_default = '1' AND del_flag = '0'")
    Resume selectDefaultResume(@Param("seekerId") Long seekerId);

    /**
     * 清除默认标记
     */
    @Update("UPDATE resume SET is_default = '0' WHERE seeker_id = #{seekerId} AND del_flag = '0'")
    int clearDefaultFlag(@Param("seekerId") Long seekerId);
}
