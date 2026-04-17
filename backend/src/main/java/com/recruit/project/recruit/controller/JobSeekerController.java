package com.recruit.project.recruit.controller;

import com.recruit.common.annotation.Log;
import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.core.page.TableDataInfo;
import com.recruit.common.enums.BusinessType;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.project.recruit.domain.JobApplication;
import com.recruit.project.recruit.domain.JobSeekerProfile;
import com.recruit.project.recruit.domain.Resume;
import com.recruit.project.recruit.service.IApplicationService;
import com.recruit.project.recruit.service.IJobSeekerService;
import com.recruit.project.recruit.service.IResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 求职者控制器
 *
 * @author Recruit
 */
@Tag(name = "求职者管理")
@RestController
@RequestMapping("/recruit/seeker")
public class JobSeekerController {

    private final IJobSeekerService seekerService;
    private final IResumeService resumeService;
    private final IApplicationService applicationService;

    public JobSeekerController(IJobSeekerService seekerService, IResumeService resumeService,
                               IApplicationService applicationService) {
        this.seekerService = seekerService;
        this.resumeService = resumeService;
        this.applicationService = applicationService;
    }

    /**
     * 获取个人资料
     */
    @Operation(summary = "获取个人资料")
    @GetMapping("/profile")
    public AjaxResult getProfile() {
        JobSeekerProfile profile = seekerService.getOrCreateProfile(SecurityUtils.getUserId());
        return AjaxResult.success(profile);
    }

    /**
     * 更新个人资料
     */
    @Operation(summary = "更新个人资料")
    @Log(title = "求职者管理", businessType = BusinessType.UPDATE)
    @PutMapping("/profile")
    public AjaxResult updateProfile(@Valid @RequestBody JobSeekerProfile profile) {
        JobSeekerProfile existing = seekerService.selectByUserId(SecurityUtils.getUserId());
        if (existing != null) {
            profile.setSeekerId(existing.getSeekerId());
            return AjaxResult.success(seekerService.updateProfile(profile));
        }
        profile.setUserId(SecurityUtils.getUserId());
        return AjaxResult.success(seekerService.insertProfile(profile));
    }

    // ========== 简历管理 ==========

    /**
     * 获取简历列表
     */
    @Operation(summary = "获取简历列表")
    @GetMapping("/resume/list")
    public AjaxResult resumeList() {
        JobSeekerProfile profile = seekerService.getOrCreateProfile(SecurityUtils.getUserId());
        List<Resume> list = resumeService.selectResumeBySeekerIdList(profile.getSeekerId());
        return AjaxResult.success(list);
    }

    /**
     * 获取简历详情
     */
    @Operation(summary = "获取简历详情")
    @GetMapping("/resume/{resumeId}")
    public AjaxResult resumeInfo(@PathVariable Long resumeId) {
        return AjaxResult.success(resumeService.selectResumeById(resumeId));
    }

    /**
     * 创建简历
     */
    @Operation(summary = "创建简历")
    @Log(title = "简历管理", businessType = BusinessType.INSERT)
    @PostMapping("/resume")
    public AjaxResult createResume(@Valid @RequestBody Resume resume) {
        JobSeekerProfile profile = seekerService.getOrCreateProfile(SecurityUtils.getUserId());
        resume.setSeekerId(profile.getSeekerId());
        return AjaxResult.success(resumeService.insertResume(resume));
    }

    /**
     * 更新简历
     */
    @Operation(summary = "更新简历")
    @Log(title = "简历管理", businessType = BusinessType.UPDATE)
    @PutMapping("/resume")
    public AjaxResult updateResume(@Valid @RequestBody Resume resume) {
        return AjaxResult.success(resumeService.updateResume(resume));
    }

    /**
     * 设置默认简历
     */
    @Operation(summary = "设置默认简历")
    @PutMapping("/resume/default/{resumeId}")
    public AjaxResult setDefaultResume(@PathVariable Long resumeId) {
        JobSeekerProfile profile = seekerService.getOrCreateProfile(SecurityUtils.getUserId());
        return AjaxResult.success(resumeService.setDefaultResume(profile.getSeekerId(), resumeId));
    }

    /**
     * 删除简历
     */
    @Operation(summary = "删除简历")
    @Log(title = "简历管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/resume/{resumeIds}")
    public AjaxResult deleteResume(@PathVariable Long[] resumeIds) {
        return AjaxResult.success(resumeService.deleteResumeByIds(resumeIds));
    }

    // ========== 投递管理 ==========

    /**
     * 投递简历
     */
    @Operation(summary = "投递简历")
    @Log(title = "简历投递", businessType = BusinessType.INSERT)
    @PostMapping("/apply")
    public AjaxResult apply(@RequestParam Long positionId, @RequestParam(required = false) Long resumeId) {
        JobSeekerProfile profile = seekerService.getOrCreateProfile(SecurityUtils.getUserId());
        // 如果未指定简历，使用默认简历
        if (resumeId == null) {
            Resume defaultResume = resumeService.selectDefaultResume(profile.getSeekerId());
            if (defaultResume != null) {
                resumeId = defaultResume.getResumeId();
            }
        }
        return AjaxResult.success(applicationService.applyPosition(positionId, profile.getSeekerId(), resumeId));
    }

    /**
     * 我的投递列表
     */
    @Operation(summary = "我的投递列表")
    @GetMapping("/applications")
    public TableDataInfo<JobApplication> myApplications(@RequestParam(required = false) String status,
                                                        @RequestParam(defaultValue = "1") Integer pageNum,
                                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        JobSeekerProfile profile = seekerService.getOrCreateProfile(SecurityUtils.getUserId());
        List<JobApplication> list = applicationService.selectBySeekerIdList(profile.getSeekerId(), status);
        // 空值安全处理
        if (list == null) {
            return TableDataInfo.success(List.of(), 0);
        }
        // 安全的分页处理
        int total = list.size();
        if (total == 0) {
            return TableDataInfo.success(List.of(), 0);
        }
        int start = (pageNum - 1) * pageSize;
        if (start >= total) {
            return TableDataInfo.success(List.of(), total);
        }
        int end = Math.min(start + pageSize, total);
        List<JobApplication> pageList = list.subList(start, end);
        return TableDataInfo.success(pageList, total);
    }

    /**
     * 检查是否已投递
     */
    @Operation(summary = "检查是否已投递")
    @GetMapping("/check-applied/{positionId}")
    public AjaxResult checkApplied(@PathVariable Long positionId) {
        JobSeekerProfile profile = seekerService.selectByUserId(SecurityUtils.getUserId());
        if (profile == null) {
            return AjaxResult.success(false);
        }
        return AjaxResult.success(applicationService.checkApplied(positionId, profile.getSeekerId()));
    }
}
