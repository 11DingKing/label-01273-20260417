package com.recruit.project.recruit.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.common.annotation.Log;
import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.core.page.TableDataInfo;
import com.recruit.common.enums.BusinessType;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.framework.security.LoginUser;
import com.recruit.project.recruit.domain.CompanyProfile;
import com.recruit.project.recruit.domain.JobApplication;
import com.recruit.project.recruit.service.IApplicationService;
import com.recruit.project.recruit.service.ICompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 简历投递管理控制器（HR端）
 *
 * @author Recruit
 */
@Tag(name = "简历投递管理")
@RestController
@RequestMapping("/recruit/application")
public class ApplicationController {

    private final IApplicationService applicationService;
    private final ICompanyService companyService;

    public ApplicationController(IApplicationService applicationService, ICompanyService companyService) {
        this.applicationService = applicationService;
        this.companyService = companyService;
    }

    /**
     * 获取投递列表
     */
    @Operation(summary = "获取投递列表")
    @GetMapping("/list")
    public TableDataInfo<JobApplication> list(@RequestParam(required = false) Long positionId,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        Long companyId = null;
        
        // 检查用户类型，管理员可以查看所有投递
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String userType = (loginUser != null && loginUser.getUser() != null) 
                ? loginUser.getUser().getUserType() : null;
        if (!"00".equals(userType)) {
            // HR只能查看自己公司的投递
            CompanyProfile company = companyService.selectByUserId(SecurityUtils.getUserId());
            if (company == null) {
                return TableDataInfo.success(List.of(), 0);
            }
            companyId = company.getCompanyId();
        }
        
        Page<JobApplication> page = new Page<>(pageNum, pageSize);
        IPage<JobApplication> result = applicationService.selectByPositionPage(page, companyId, positionId, status);
        // 空值安全处理
        if (result == null || result.getRecords() == null) {
            return TableDataInfo.success(List.of(), 0);
        }
        return TableDataInfo.success(result.getRecords(), result.getTotal());
    }

    /**
     * 获取投递详情
     */
    @Operation(summary = "获取投递详情")
    @GetMapping("/{applicationId}")
    public AjaxResult getInfo(@PathVariable Long applicationId) {
        return AjaxResult.success(applicationService.selectApplicationById(applicationId));
    }

    /**
     * 更新投递状态
     */
    @Operation(summary = "更新投递状态")
    @Log(title = "投递管理", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestParam Long applicationId,
                                   @RequestParam String status,
                                   @RequestParam(required = false) String remark) {
        return AjaxResult.success(applicationService.updateApplicationStatus(applicationId, status, remark));
    }

    /**
     * 收藏/取消收藏
     */
    @Operation(summary = "收藏/取消收藏")
    @PostMapping("/collect/{applicationId}")
    public AjaxResult collect(@PathVariable Long applicationId, @RequestParam boolean collected) {
        return AjaxResult.success(applicationService.toggleCollect(applicationId, collected));
    }

    /**
     * 批量通过
     */
    @Operation(summary = "批量通过")
    @Log(title = "投递管理", businessType = BusinessType.UPDATE)
    @PutMapping("/batch/pass")
    public AjaxResult batchPass(@RequestBody Long[] applicationIds) {
        int count = 0;
        for (Long id : applicationIds) {
            count += applicationService.updateApplicationStatus(id, "1", null);
        }
        return AjaxResult.success(count);
    }

    /**
     * 批量淘汰
     */
    @Operation(summary = "批量淘汰")
    @Log(title = "投递管理", businessType = BusinessType.UPDATE)
    @PutMapping("/batch/reject")
    public AjaxResult batchReject(@RequestBody Long[] applicationIds) {
        int count = 0;
        for (Long id : applicationIds) {
            count += applicationService.updateApplicationStatus(id, "5", null);
        }
        return AjaxResult.success(count);
    }
}
