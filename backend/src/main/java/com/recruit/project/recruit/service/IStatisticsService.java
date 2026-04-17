package com.recruit.project.recruit.service;

import java.util.List;
import java.util.Map;

/**
 * 数据统计服务接口
 *
 * @author Recruit
 */
public interface IStatisticsService {

    /**
     * 获取仪表盘数据
     */
    Map<String, Object> getDashboardData(Long companyId);

    /**
     * 获取职位统计
     */
    Map<String, Object> getPositionStatistics(Long companyId);

    /**
     * 获取投递统计
     */
    Map<String, Object> getApplicationStatistics(Long companyId);

    /**
     * 获取面试转化率
     */
    Map<String, Object> getInterviewConversion(Long companyId);

    /**
     * 获取趋势分析
     */
    List<Map<String, Object>> getTrendAnalysis(Long companyId, String type, int days);

    /**
     * 获取求职者仪表盘数据
     */
    Map<String, Object> getSeekerDashboardData(Long seekerId);

    // ==================== 全局统计方法（管理员使用） ====================

    /**
     * 获取全局仪表盘数据
     */
    Map<String, Object> getGlobalDashboardData();

    /**
     * 获取全局职位统计
     */
    Map<String, Object> getGlobalPositionStatistics();

    /**
     * 获取全局投递统计
     */
    Map<String, Object> getGlobalApplicationStatistics();

    /**
     * 获取全局面试转化率
     */
    Map<String, Object> getGlobalInterviewConversion();

    /**
     * 获取全局趋势分析
     */
    List<Map<String, Object>> getGlobalTrendAnalysis(String type, int days);
}
