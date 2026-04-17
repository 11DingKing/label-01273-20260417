package com.recruit.project.recruit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.recruit.domain.CompanyProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 企业信息数据层
 *
 * @author Recruit
 */
@Mapper
public interface CompanyProfileMapper extends BaseMapper<CompanyProfile> {

    /**
     * 根据用户ID查询企业
     */
    @Select("SELECT * FROM company_profile WHERE user_id = #{userId} AND del_flag = '0'")
    CompanyProfile selectByUserId(@Param("userId") Long userId);

    /**
     * 根据企业名称查询
     */
    @Select("SELECT * FROM company_profile WHERE company_name = #{companyName} AND del_flag = '0'")
    CompanyProfile selectByCompanyName(@Param("companyName") String companyName);
}
