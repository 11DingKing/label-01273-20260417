package com.recruit.project.recruit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.project.recruit.domain.CompanyProfile;
import com.recruit.project.recruit.mapper.CompanyProfileMapper;
import com.recruit.project.recruit.service.ICompanyService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 企业服务实现
 *
 * @author Recruit
 */
@Service
public class CompanyServiceImpl extends ServiceImpl<CompanyProfileMapper, CompanyProfile> implements ICompanyService {

    private static final Logger log = LoggerFactory.getLogger(CompanyServiceImpl.class);

    private final CompanyProfileMapper companyMapper;

    public CompanyServiceImpl(CompanyProfileMapper companyMapper) {
        this.companyMapper = companyMapper;
    }

    @Override
    public CompanyProfile selectByUserId(Long userId) {
        return companyMapper.selectByUserId(userId);
    }

    @Override
    public List<CompanyProfile> selectCompanyList(CompanyProfile company) {
        LambdaQueryWrapper<CompanyProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(company.getCompanyName()), CompanyProfile::getCompanyName, company.getCompanyName())
                .eq(StringUtils.isNotBlank(company.getIndustry()), CompanyProfile::getIndustry, company.getIndustry())
                .eq(StringUtils.isNotBlank(company.getCity()), CompanyProfile::getCity, company.getCity())
                .eq(StringUtils.isNotBlank(company.getVerifyStatus()), CompanyProfile::getVerifyStatus, company.getVerifyStatus())
                .eq(CompanyProfile::getDelFlag, "0")
                .orderByDesc(CompanyProfile::getCreateTime);
        return companyMapper.selectList(wrapper);
    }

    @Override
    public CompanyProfile selectCompanyById(Long companyId) {
        return companyMapper.selectById(companyId);
    }

    @Override
    public int insertCompany(CompanyProfile company) {
        company.setVerifyStatus("0");
        company.setStatus("0");
        company.setDelFlag("0");
        return companyMapper.insert(company);
    }

    @Override
    public int updateCompany(CompanyProfile company) {
        log.info("更新企业信息: {}", company.getCompanyId());
        return companyMapper.updateById(company);
    }

    @Override
    public int verifyCompany(Long companyId, String verifyStatus) {
        CompanyProfile company = new CompanyProfile();
        company.setCompanyId(companyId);
        company.setVerifyStatus(verifyStatus);
        log.info("审核企业: companyId={}, status={}", companyId, verifyStatus);
        return companyMapper.updateById(company);
    }
}
