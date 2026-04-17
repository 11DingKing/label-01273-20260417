package com.recruit.project.recruit.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.recruit.domain.CompanyProfile;

import java.util.List;

/**
 * 企业服务接口
 *
 * @author Recruit
 */
public interface ICompanyService extends IService<CompanyProfile> {

    /**
     * 根据用户ID查询企业
     */
    CompanyProfile selectByUserId(Long userId);

    /**
     * 查询企业列表
     */
    List<CompanyProfile> selectCompanyList(CompanyProfile company);

    /**
     * 查询企业详情
     */
    CompanyProfile selectCompanyById(Long companyId);

    /**
     * 新增企业
     */
    int insertCompany(CompanyProfile company);

    /**
     * 修改企业
     */
    int updateCompany(CompanyProfile company);

    /**
     * 审核企业
     */
    int verifyCompany(Long companyId, String verifyStatus);
}
