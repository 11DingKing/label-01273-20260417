package com.recruit.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.system.domain.SysOperLog;

import java.util.List;

/**
 * 操作日志服务接口
 *
 * @author Recruit
 */
public interface ISysOperLogService extends IService<SysOperLog> {

    /**
     * 新增操作日志
     */
    void insertOperlog(SysOperLog operLog);

    /**
     * 查询操作日志列表
     */
    List<SysOperLog> selectOperLogList(SysOperLog operLog);

    /**
     * 批量删除操作日志
     */
    int deleteOperLogByIds(Long[] operIds);

    /**
     * 清空操作日志
     */
    void cleanOperLog();
}
