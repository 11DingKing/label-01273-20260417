package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 消息通知数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysMessageMapper extends BaseMapper<SysMessage> {

    /**
     * 统计未读消息数量
     */
    @Select("SELECT COUNT(*) FROM sys_message WHERE receiver_id = #{userId} AND is_read = '0' AND del_flag = '0'")
    int countUnreadMessage(@Param("userId") Long userId);
}
