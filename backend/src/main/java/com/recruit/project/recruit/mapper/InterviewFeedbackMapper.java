package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.recruit.domain.InterviewFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 面试反馈数据层
 *
 * @author Recruit
 */
@Mapper
public interface InterviewFeedbackMapper extends BaseMapper<InterviewFeedback> {

    /**
     * 根据面试ID查询反馈
     */
    @Select("SELECT * FROM interview_feedback WHERE interview_id = #{interviewId} AND del_flag = '0'")
    InterviewFeedback selectByInterviewId(@Param("interviewId") Long interviewId);

    /**
     * 根据申请ID查询所有面试反馈
     */
    List<InterviewFeedback> selectByApplicationId(@Param("applicationId") Long applicationId);
}
