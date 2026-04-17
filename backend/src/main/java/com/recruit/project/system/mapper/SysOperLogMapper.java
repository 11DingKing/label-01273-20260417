package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}
