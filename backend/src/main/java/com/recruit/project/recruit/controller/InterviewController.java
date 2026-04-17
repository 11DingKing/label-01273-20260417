package com.recruit.project.recruit.controller;

import com.recruit.common.annotation.Log;
import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.core.page.TableDataInfo;
import com.recruit.common.enums.BusinessType;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.framework.security.LoginUser;
import com.recruit.project.recruit.domain.CompanyProfile;
import com.recruit.project.recruit.domain.Interview;
import com.recruit.project.recruit.domain.InterviewFeedback;
import com.recruit.project.recruit.service.ICompanyService;
import com.recruit.project.recruit.service.IInterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 面试管理控制器
 *
 * @author Recruit
 */
@Tag(name = "面试管理")
@RestController
@RequestMapping("/recruit/interview")
public class InterviewController {

    private final IInterviewService interviewService;
    private final ICompanyService companyService;

    public InterviewController(IInterviewService interviewService, ICompanyService companyService) {
        this.interviewService = interviewService;
        this.companyService = companyService;
    }

    /**
     * 获取面试列表
     */
    @Operation(summary = "获取面试列表")
    @GetMapping("/list")
    public TableDataInfo<Interview> list(@RequestParam(required = false) String status,
                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        Long companyId = null;
        
        // 检查用户类型，管理员可以查看所有面试
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String userType = (loginUser != null && loginUser.getUser() != null) 
                ? loginUser.getUser().getUserType() : null;
        if (!"00".equals(userType)) {
            // HR只能查看自己公司的面试
            CompanyProfile company = companyService.selectByUserId(SecurityUtils.getUserId());
            if (company == null) {
                return TableDataInfo.success(List.of(), 0);
            }
            companyId = company.getCompanyId();
        }
        
        List<Interview> list = interviewService.selectInterviewList(companyId, status);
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
        List<Interview> pageList = list.subList(start, end);
        return TableDataInfo.success(pageList, total);
    }

    /**
     * 获取面试详情
     */
    @Operation(summary = "获取面试详情")
    @GetMapping("/{interviewId}")
    public AjaxResult getInfo(@PathVariable Long interviewId) {
        Interview interview = interviewService.selectInterviewById(interviewId);
        // 附带反馈信息
        if (interview != null) {
            InterviewFeedback feedback = interviewService.selectFeedbackByInterviewId(interviewId);
            AjaxResult result = AjaxResult.success(interview);
            result.put("feedback", feedback);
            return result;
        }
        return AjaxResult.success(interview);
    }

    /**
     * 根据申请查询面试列表
     */
    @Operation(summary = "根据申请查询面试列表")
    @GetMapping("/application/{applicationId}")
    public AjaxResult listByApplication(@PathVariable Long applicationId) {
        return AjaxResult.success(interviewService.selectByApplicationId(applicationId));
    }

    /**
     * 安排面试
     */
    @Operation(summary = "安排面试")
    @Log(title = "面试管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult arrange(@Valid @RequestBody Interview interview) {
        return AjaxResult.success(interviewService.arrangeInterview(interview));
    }

    /**
     * 修改面试
     */
    @Operation(summary = "修改面试")
    @Log(title = "面试管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody Interview interview) {
        return AjaxResult.success(interviewService.updateInterview(interview));
    }

    /**
     * 更新面试状态
     */
    @Operation(summary = "更新面试状态")
    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestParam Long interviewId, @RequestParam String status) {
        return AjaxResult.success(interviewService.updateInterviewStatus(interviewId, status));
    }

    /**
     * 提交面试反馈
     */
    @Operation(summary = "提交面试反馈")
    @Log(title = "面试管理", businessType = BusinessType.INSERT)
    @PostMapping("/feedback")
    public AjaxResult submitFeedback(@Valid @RequestBody InterviewFeedback feedback) {
        return AjaxResult.success(interviewService.submitFeedback(feedback));
    }

    /**
     * 录用/不录用
     */
    @Operation(summary = "录用结果")
    @Log(title = "面试管理", businessType = BusinessType.UPDATE)
    @PutMapping("/result")
    public AjaxResult handleResult(@RequestParam Long applicationId, @RequestParam String result) {
        return AjaxResult.success(interviewService.handleResult(applicationId, result));
    }
}
