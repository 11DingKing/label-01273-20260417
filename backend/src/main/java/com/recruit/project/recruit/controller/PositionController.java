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
import com.recruit.project.recruit.domain.JobPosition;
import com.recruit.project.recruit.service.ICompanyService;
import com.recruit.project.recruit.service.IPositionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 职位管理控制器
 *
 * @author Recruit
 */
@Tag(name = "职位管理")
@RestController
@RequestMapping("/recruit/position")
public class PositionController {

    private final IPositionService positionService;
    private final ICompanyService companyService;

    public PositionController(IPositionService positionService, ICompanyService companyService) {
        this.positionService = positionService;
        this.companyService = companyService;
    }

    /**
     * 搜索职位（公开接口）
     */
    @Operation(summary = "搜索职位")
    @GetMapping("/search")
    public TableDataInfo<JobPosition> search(JobPosition query,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(defaultValue = "latest") String orderBy) {
        query.setStatus("1"); // 只搜索已发布的职位
        Page<JobPosition> page = new Page<>(pageNum, pageSize);
        IPage<JobPosition> result = positionService.searchPositions(page, query, orderBy);
        // 空值安全处理
        if (result == null || result.getRecords() == null) {
            return TableDataInfo.success(List.of(), 0);
        }
        return TableDataInfo.success(result.getRecords(), result.getTotal());
    }

    /**
     * 职位详情（公开接口）
     */
    @Operation(summary = "职位详情")
    @GetMapping("/public/{positionId}")
    public AjaxResult getPublicInfo(@PathVariable Long positionId) {
        JobPosition position = positionService.selectPositionById(positionId);
        if (position != null) {
            positionService.incrementViewCount(positionId);
        }
        return AjaxResult.success(position);
    }

    /**
     * 获取企业职位列表
     */
    @Operation(summary = "获取企业职位列表")
    @GetMapping("/list")
    public TableDataInfo<JobPosition> list(@RequestParam(required = false) String status,
                                           @RequestParam(required = false) String title,
                                           @RequestParam(required = false) String category,
                                           @RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize) {
        List<JobPosition> list;
        
        // 检查用户类型，管理员可以查看所有职位
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String userType = (loginUser != null && loginUser.getUser() != null) 
                ? loginUser.getUser().getUserType() : null;
        if ("00".equals(userType)) {
            // 管理员查看所有职位
            JobPosition query = new JobPosition();
            query.setTitle(title);
            query.setStatus(status);
            query.setCategory(category);
            list = positionService.selectPositionList(query);
        } else {
            // HR只能查看自己公司的职位
            CompanyProfile company = companyService.selectByUserId(SecurityUtils.getUserId());
            if (company == null) {
                return TableDataInfo.success(List.of(), 0);
            }
            list = positionService.selectPositionListByCompanyId(company.getCompanyId());
            // 空值安全处理
            if (list == null) {
                return TableDataInfo.success(List.of(), 0);
            }
            // 筛选状态
            if (status != null && !status.isEmpty()) {
                list = list.stream().filter(p -> status.equals(p.getStatus())).toList();
            }
            // 筛选职位名称（模糊匹配）
            if (title != null && !title.isEmpty()) {
                final String searchTitle = title.toLowerCase();
                list = list.stream().filter(p -> p.getTitle() != null && p.getTitle().toLowerCase().contains(searchTitle)).toList();
            }
            // 筛选职位类别
            if (category != null && !category.isEmpty()) {
                list = list.stream().filter(p -> category.equals(p.getCategory())).toList();
            }
        }
        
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
        List<JobPosition> pageList = list.subList(start, end);
        return TableDataInfo.success(pageList, total);
    }

    /**
     * 获取职位详情
     */
    @Operation(summary = "获取职位详情")
    @GetMapping("/{positionId}")
    public AjaxResult getInfo(@PathVariable Long positionId) {
        return AjaxResult.success(positionService.selectPositionById(positionId));
    }

    /**
     * 发布职位
     */
    @Operation(summary = "发布职位")
    @Log(title = "职位管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult publish(@Valid @RequestBody JobPosition position) {
        CompanyProfile company = companyService.selectByUserId(SecurityUtils.getUserId());
        if (company == null) {
            return AjaxResult.error("请先完善企业信息");
        }
        position.setCompanyId(company.getCompanyId());
        return AjaxResult.success(positionService.publishPosition(position));
    }

    /**
     * 修改职位
     */
    @Operation(summary = "修改职位")
    @Log(title = "职位管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody JobPosition position) {
        return AjaxResult.success(positionService.updatePosition(position));
    }

    /**
     * 修改职位状态（上下架）
     */
    @Operation(summary = "修改职位状态")
    @Log(title = "职位管理", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public AjaxResult changeStatus(@RequestParam Long positionId, @RequestParam String status) {
        return AjaxResult.success(positionService.updatePositionStatus(positionId, status));
    }

    /**
     * 删除职位
     */
    @Operation(summary = "删除职位")
    @Log(title = "职位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{positionIds}")
    public AjaxResult remove(@PathVariable Long[] positionIds) {
        return AjaxResult.success(positionService.deletePositionByIds(positionIds));
    }
}
