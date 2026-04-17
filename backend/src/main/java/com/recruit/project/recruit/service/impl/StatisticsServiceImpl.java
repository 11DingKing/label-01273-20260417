package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.project.recruit.domain.JobApplication;
import com.recruit.project.recruit.domain.JobPosition;
import com.recruit.project.recruit.domain.Resume;
import com.recruit.project.recruit.mapper.InterviewMapper;
import com.recruit.project.recruit.mapper.JobApplicationMapper;
import com.recruit.project.recruit.mapper.JobPositionMapper;
import com.recruit.project.recruit.mapper.ResumeMapper;
import com.recruit.project.recruit.service.IStatisticsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 数据统计服务实现
 *
 * @author Recruit
 */
@Service
public class StatisticsServiceImpl implements IStatisticsService {

    private final JobPositionMapper positionMapper;
    private final JobApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;
    private final ResumeMapper resumeMapper;

    public StatisticsServiceImpl(JobPositionMapper positionMapper, JobApplicationMapper applicationMapper,
                                  InterviewMapper interviewMapper, ResumeMapper resumeMapper) {
        this.positionMapper = positionMapper;
        this.applicationMapper = applicationMapper;
        this.interviewMapper = interviewMapper;
        this.resumeMapper = resumeMapper;
    }

    @Override
    public Map<String, Object> getDashboardData(Long companyId) {
        Map<String, Object> data = new HashMap<>();

        // 职位统计
        LambdaQueryWrapper<JobPosition> positionWrapper = new LambdaQueryWrapper<>();
        positionWrapper.eq(JobPosition::getCompanyId, companyId).eq(JobPosition::getDelFlag, "0");
        long totalPositions = positionMapper.selectCount(positionWrapper);

        positionWrapper.eq(JobPosition::getStatus, "1");
        long activePositions = positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId)
                .eq(JobPosition::getStatus, "1")
                .eq(JobPosition::getDelFlag, "0"));

        // 投递统计
        int pendingApplications = applicationMapper.countByStatus(companyId, "0");
        int passedApplications = applicationMapper.countByStatus(companyId, "1");

        // 面试统计
        int pendingInterviews = interviewMapper.countByStatus(companyId, "0");
        int completedInterviews = interviewMapper.countByStatus(companyId, "3");

        data.put("totalPositions", totalPositions);
        data.put("activePositions", activePositions);
        data.put("pendingApplications", pendingApplications);
        data.put("passedApplications", passedApplications);
        data.put("pendingInterviews", pendingInterviews);
        data.put("completedInterviews", completedInterviews);

        // 今日数据
        data.put("todayApplications", 0);
        data.put("todayInterviews", 0);

        return data;
    }

    @Override
    public Map<String, Object> getPositionStatistics(Long companyId) {
        Map<String, Object> data = new HashMap<>();

        // 按状态统计
        Map<String, Long> statusCount = new HashMap<>();
        statusCount.put("draft", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId).eq(JobPosition::getStatus, "0").eq(JobPosition::getDelFlag, "0")));
        statusCount.put("published", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId).eq(JobPosition::getStatus, "1").eq(JobPosition::getDelFlag, "0")));
        statusCount.put("offline", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId).eq(JobPosition::getStatus, "2").eq(JobPosition::getDelFlag, "0")));
        statusCount.put("closed", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId).eq(JobPosition::getStatus, "3").eq(JobPosition::getDelFlag, "0")));

        data.put("statusCount", statusCount);

        // 浏览量排行
        List<JobPosition> topViews = positionMapper.selectList(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId)
                .eq(JobPosition::getDelFlag, "0")
                .orderByDesc(JobPosition::getViewCount)
                .last("LIMIT 5"));
        data.put("topViews", topViews);

        // 投递量排行
        List<JobPosition> topApplies = positionMapper.selectList(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getCompanyId, companyId)
                .eq(JobPosition::getDelFlag, "0")
                .orderByDesc(JobPosition::getApplyCount)
                .last("LIMIT 5"));
        data.put("topApplies", topApplies);

        return data;
    }

    @Override
    public Map<String, Object> getApplicationStatistics(Long companyId) {
        Map<String, Object> data = new HashMap<>();

        // 按状态统计
        Map<String, Integer> statusCount = new HashMap<>();
        statusCount.put("pending", applicationMapper.countByStatus(companyId, "0"));
        statusCount.put("passed", applicationMapper.countByStatus(companyId, "1"));
        statusCount.put("interviewing", applicationMapper.countByStatus(companyId, "3"));
        statusCount.put("hired", applicationMapper.countByStatus(companyId, "4"));
        statusCount.put("rejected", applicationMapper.countByStatus(companyId, "5"));

        data.put("statusCount", statusCount);

        // 计算转化率
        int total = statusCount.values().stream().mapToInt(Integer::intValue).sum();
        if (total > 0) {
            data.put("passRate", String.format("%.1f%%", statusCount.get("passed") * 100.0 / total));
            data.put("hireRate", String.format("%.1f%%", statusCount.get("hired") * 100.0 / total));
        } else {
            data.put("passRate", "0%");
            data.put("hireRate", "0%");
        }

        return data;
    }

    @Override
    public Map<String, Object> getInterviewConversion(Long companyId) {
        Map<String, Object> data = new HashMap<>();

        // 面试统计
        int pending = interviewMapper.countByStatus(companyId, "0");
        int confirmed = interviewMapper.countByStatus(companyId, "1");
        int completed = interviewMapper.countByStatus(companyId, "3");
        int cancelled = interviewMapper.countByStatus(companyId, "4");

        data.put("pending", pending);
        data.put("confirmed", confirmed);
        data.put("completed", completed);
        data.put("cancelled", cancelled);

        // 计算到面率
        int total = pending + confirmed + completed + cancelled;
        if (total > 0) {
            data.put("attendRate", String.format("%.1f%%", (completed + confirmed) * 100.0 / total));
            data.put("cancelRate", String.format("%.1f%%", cancelled * 100.0 / total));
        } else {
            data.put("attendRate", "0%");
            data.put("cancelRate", "0%");
        }

        return data;
    }

    @Override
    public List<Map<String, Object>> getTrendAnalysis(Long companyId, String type, int days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", (int) (Math.random() * 20)); // 模拟数据
            trend.add(item);
        }

        return trend;
    }

    @Override
    public Map<String, Object> getSeekerDashboardData(Long seekerId) {
        Map<String, Object> data = new HashMap<>();

        if (seekerId == null) {
            data.put("resumeCount", 0);
            data.put("applicationCount", 0);
            data.put("interviewCount", 0);
            data.put("viewedCount", 0);
            return data;
        }

        // 简历数量
        long resumeCount = resumeMapper.selectCount(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getSeekerId, seekerId)
                .eq(Resume::getDelFlag, "0"));
        data.put("resumeCount", resumeCount);

        // 投递数量
        long applicationCount = applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getSeekerId, seekerId)
                .eq(JobApplication::getDelFlag, "0"));
        data.put("applicationCount", applicationCount);

        // 面试邀请数量（状态为面试邀请或面试中的投递）
        long interviewCount = applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getSeekerId, seekerId)
                .in(JobApplication::getStatus, Arrays.asList("2", "3"))
                .eq(JobApplication::getDelFlag, "0"));
        data.put("interviewCount", interviewCount);

        // 简历被查看次数（模拟数据，实际应从简历浏览记录表获取）
        data.put("viewedCount", (int)(Math.random() * 50) + 10);

        return data;
    }

    // ==================== 全局统计方法（管理员使用） ====================

    @Override
    public Map<String, Object> getGlobalDashboardData() {
        Map<String, Object> data = new HashMap<>();

        // 全局职位统计
        long totalPositions = positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getDelFlag, "0"));
        long activePositions = positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getStatus, "1")
                .eq(JobPosition::getDelFlag, "0"));

        // 全局投递统计
        long pendingApplications = applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "0")
                .eq(JobApplication::getDelFlag, "0"));
        long passedApplications = applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "1")
                .eq(JobApplication::getDelFlag, "0"));

        // 全局面试统计
        int pendingInterviews = interviewMapper.countGlobalByStatus("0");
        int completedInterviews = interviewMapper.countGlobalByStatus("3");

        data.put("totalPositions", totalPositions);
        data.put("activePositions", activePositions);
        data.put("pendingApplications", pendingApplications);
        data.put("passedApplications", passedApplications);
        data.put("pendingInterviews", pendingInterviews);
        data.put("completedInterviews", completedInterviews);
        data.put("todayApplications", 0);
        data.put("todayInterviews", 0);

        return data;
    }

    @Override
    public Map<String, Object> getGlobalPositionStatistics() {
        Map<String, Object> data = new HashMap<>();

        // 按状态统计
        Map<String, Long> statusCount = new HashMap<>();
        statusCount.put("draft", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getStatus, "0").eq(JobPosition::getDelFlag, "0")));
        statusCount.put("published", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getStatus, "1").eq(JobPosition::getDelFlag, "0")));
        statusCount.put("offline", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getStatus, "2").eq(JobPosition::getDelFlag, "0")));
        statusCount.put("closed", positionMapper.selectCount(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getStatus, "3").eq(JobPosition::getDelFlag, "0")));

        data.put("statusCount", statusCount);

        // 浏览量排行
        List<JobPosition> topViews = positionMapper.selectList(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getDelFlag, "0")
                .orderByDesc(JobPosition::getViewCount)
                .last("LIMIT 5"));
        data.put("topViews", topViews);

        // 投递量排行
        List<JobPosition> topApplies = positionMapper.selectList(new LambdaQueryWrapper<JobPosition>()
                .eq(JobPosition::getDelFlag, "0")
                .orderByDesc(JobPosition::getApplyCount)
                .last("LIMIT 5"));
        data.put("topApplies", topApplies);

        return data;
    }

    @Override
    public Map<String, Object> getGlobalApplicationStatistics() {
        Map<String, Object> data = new HashMap<>();

        // 按状态统计
        Map<String, Long> statusCount = new HashMap<>();
        statusCount.put("pending", applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "0").eq(JobApplication::getDelFlag, "0")));
        statusCount.put("passed", applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "1").eq(JobApplication::getDelFlag, "0")));
        statusCount.put("interviewing", applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "3").eq(JobApplication::getDelFlag, "0")));
        statusCount.put("hired", applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "4").eq(JobApplication::getDelFlag, "0")));
        statusCount.put("rejected", applicationMapper.selectCount(new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getStatus, "5").eq(JobApplication::getDelFlag, "0")));

        data.put("statusCount", statusCount);

        // 计算转化率
        long total = statusCount.values().stream().mapToLong(Long::longValue).sum();
        if (total > 0) {
            data.put("passRate", String.format("%.1f%%", statusCount.get("passed") * 100.0 / total));
            data.put("hireRate", String.format("%.1f%%", statusCount.get("hired") * 100.0 / total));
        } else {
            data.put("passRate", "0%");
            data.put("hireRate", "0%");
        }

        return data;
    }

    @Override
    public Map<String, Object> getGlobalInterviewConversion() {
        Map<String, Object> data = new HashMap<>();

        // 面试统计
        int pending = interviewMapper.countGlobalByStatus("0");
        int confirmed = interviewMapper.countGlobalByStatus("1");
        int completed = interviewMapper.countGlobalByStatus("3");
        int cancelled = interviewMapper.countGlobalByStatus("4");

        data.put("pending", pending);
        data.put("confirmed", confirmed);
        data.put("completed", completed);
        data.put("cancelled", cancelled);

        // 计算到面率
        int total = pending + confirmed + completed + cancelled;
        if (total > 0) {
            data.put("attendRate", String.format("%.1f%%", (completed + confirmed) * 100.0 / total));
            data.put("cancelRate", String.format("%.1f%%", cancelled * 100.0 / total));
        } else {
            data.put("attendRate", "0%");
            data.put("cancelRate", "0%");
        }

        return data;
    }

    @Override
    public List<Map<String, Object>> getGlobalTrendAnalysis(String type, int days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", (int) (Math.random() * 30)); // 模拟数据
            trend.add(item);
        }

        return trend;
    }
}
