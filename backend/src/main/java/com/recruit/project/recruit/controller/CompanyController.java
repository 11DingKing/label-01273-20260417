package com.recruit.project.recruit.controller;

import com.recruit.common.annotation.Log;
import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.core.page.TableDataInfo;
import com.recruit.common.enums.BusinessType;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.project.recruit.domain.CompanyProfile;
import com.recruit.project.recruit.service.ICompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业管理控制器
 *
 * @author Recruit
 */
@Tag(name = "企业管理")
@RestController
@RequestMapping("/recruit/company")
public class CompanyController {

    private final ICompanyService companyService;

    public CompanyController(ICompanyService companyService) {
        this.companyService = companyService;
    }

    /**
     * 获取当前用户的企业信息
     */
    @Operation(summary = "获取当前企业信息")
    @GetMapping("/profile")
    public AjaxResult getProfile() {
        CompanyProfile company = companyService.selectByUserId(SecurityUtils.getUserId());
        return AjaxResult.success(company);
    }

    /**
     * 更新企业信息
     */
    @Operation(summary = "更新企业信息")
    @Log(title = "企业管理", businessType = BusinessType.UPDATE)
    @PutMapping("/profile")
    public AjaxResult updateProfile(@Valid @RequestBody CompanyProfile company) {
        CompanyProfile existing = companyService.selectByUserId(SecurityUtils.getUserId());
        if (existing == null) {
            company.setUserId(SecurityUtils.getUserId());
            return AjaxResult.success(companyService.insertCompany(company));
        }
        company.setCompanyId(existing.getCompanyId());
        return AjaxResult.success(companyService.updateCompany(company));
    }

    /**
     * 获取企业列表（管理员）
     */
    @Operation(summary = "获取企业列表")
    @PreAuthorize("@ss.hasPermi('recruit:company:list')")
    @GetMapping("/list")
    public TableDataInfo<CompanyProfile> list(CompanyProfile company,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        List<CompanyProfile> list = companyService.selectCompanyList(company);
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
        List<CompanyProfile> pageList = list.subList(start, end);
        return TableDataInfo.success(pageList, total);
    }

    /**
     * 获取企业详情
     */
    @Operation(summary = "获取企业详情")
    @GetMapping("/{companyId}")
    public AjaxResult getInfo(@PathVariable Long companyId) {
        return AjaxResult.success(companyService.selectCompanyById(companyId));
    }

    /**
     * 公开接口-获取企业详情
     */
    @Operation(summary = "公开获取企业详情")
    @GetMapping("/public/{companyId}")
    public AjaxResult getPublicInfo(@PathVariable Long companyId) {
        CompanyProfile company = companyService.selectCompanyById(companyId);
        if (company != null) {
            // 隐藏敏感信息
            company.setContactPhone(null);
            company.setContactEmail(null);
            company.setLicenseNo(null);
        }
        return AjaxResult.success(company);
    }

    /**
     * 审核企业（管理员）
     */
    @Operation(summary = "审核企业")
    @PreAuthorize("@ss.hasPermi('recruit:company:verify')")
    @Log(title = "企业管理", businessType = BusinessType.UPDATE)
    @PutMapping("/verify")
    public AjaxResult verify(@RequestParam Long companyId, @RequestParam String verifyStatus) {
        return AjaxResult.success(companyService.verifyCompany(companyId, verifyStatus));
    }
}
