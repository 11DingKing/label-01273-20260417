package com.recruit.project.recruit.controller;

import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.project.recruit.domain.CompanyProfile;
import com.recruit.project.recruit.domain.JobSeekerProfile;
import com.recruit.project.recruit.service.ICompanyService;
import com.recruit.project.recruit.service.IJobSeekerService;
import com.recruit.project.recruit.service.IStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 数据统计控制器
 *
 * @author Recruit
 */
@Tag(name = "数据统计")
@RestController
@RequestMapping("/recruit/statistics")
public class StatisticsController {

    private final IStatisticsService statisticsService;
    private final ICompanyService companyService;
    private final IJobSeekerService jobSeekerService;

    public StatisticsController(IStatisticsService statisticsService, ICompanyService companyService, 
                                IJobSeekerService jobSeekerService) {
        this.statisticsService = statisticsService;
        this.companyService = companyService;
        this.jobSeekerService = jobSeekerService;
    }

    /**
     * 获取仪表盘数据
     * 管理员返回全局数据，HR返回企业数据
     */
    @Operation(summary = "获取仪表盘数据")
    @GetMapping("/dashboard")
    public AjaxResult dashboard() {
        Long userId = SecurityUtils.getUserId();
        // 管理员返回全局统计数据
        if (SecurityUtils.isAdmin(userId)) {
            return AjaxResult.success(statisticsService.getGlobalDashboardData());
        }
        // HR返回企业统计数据
        CompanyProfile company = companyService.selectByUserId(userId);
        if (company == null) {
            return AjaxResult.error("请先完善企业信息");
        }
        return AjaxResult.success(statisticsService.getDashboardData(company.getCompanyId()));
    }

    /**
     * 获取职位统计
     */
    @Operation(summary = "获取职位统计")
    @GetMapping("/position")
    public AjaxResult positionStatistics() {
        Long userId = SecurityUtils.getUserId();
        // 管理员返回全局统计数据
        if (SecurityUtils.isAdmin(userId)) {
            return AjaxResult.success(statisticsService.getGlobalPositionStatistics());
        }
        // HR返回企业统计数据
        CompanyProfile company = companyService.selectByUserId(userId);
        if (company == null) {
            return AjaxResult.error("请先完善企业信息");
        }
        return AjaxResult.success(statisticsService.getPositionStatistics(company.getCompanyId()));
    }

    /**
     * 获取投递统计
     */
    @Operation(summary = "获取投递统计")
    @GetMapping("/application")
    public AjaxResult applicationStatistics() {
        Long userId = SecurityUtils.getUserId();
        if (SecurityUtils.isAdmin(userId)) {
            return AjaxResult.success(statisticsService.getGlobalApplicationStatistics());
        }
        CompanyProfile company = companyService.selectByUserId(userId);
        if (company == null) {
            return AjaxResult.error("请先完善企业信息");
        }
        return AjaxResult.success(statisticsService.getApplicationStatistics(company.getCompanyId()));
    }

    /**
     * 获取面试转化率
     */
    @Operation(summary = "获取面试转化率")
    @GetMapping("/interview")
    public AjaxResult interviewConversion() {
        Long userId = SecurityUtils.getUserId();
        if (SecurityUtils.isAdmin(userId)) {
            return AjaxResult.success(statisticsService.getGlobalInterviewConversion());
        }
        CompanyProfile company = companyService.selectByUserId(userId);
        if (company == null) {
            return AjaxResult.error("请先完善企业信息");
        }
        return AjaxResult.success(statisticsService.getInterviewConversion(company.getCompanyId()));
    }

    /**
     * 获取趋势分析
     */
    @Operation(summary = "获取趋势分析")
    @GetMapping("/trend")
    public AjaxResult trendAnalysis(@RequestParam(defaultValue = "application") String type,
                                    @RequestParam(defaultValue = "7") Integer days) {
        Long userId = SecurityUtils.getUserId();
        if (SecurityUtils.isAdmin(userId)) {
            return AjaxResult.success(statisticsService.getGlobalTrendAnalysis(type, days));
        }
        CompanyProfile company = companyService.selectByUserId(userId);
        if (company == null) {
            return AjaxResult.error("请先完善企业信息");
        }
        return AjaxResult.success(statisticsService.getTrendAnalysis(company.getCompanyId(), type, days));
    }

    /**
     * 获取求职者仪表盘数据
     */
    @Operation(summary = "获取求职者仪表盘数据")
    @GetMapping("/seeker/dashboard")
    public AjaxResult seekerDashboard() {
        JobSeekerProfile seeker = jobSeekerService.selectByUserId(SecurityUtils.getUserId());
        Long seekerId = seeker != null ? seeker.getSeekerId() : null;
        return AjaxResult.success(statisticsService.getSeekerDashboardData(seekerId));
    }
}
