package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE user_name = #{userName} AND del_flag = '0'")
    SysUser selectUserByUserName(@Param("userName") String userName);

    /**
     * 根据用户ID查询用户
     */
    SysUser selectUserById(@Param("userId") Long userId);

    /**
     * 根据条件查询用户列表
     */
    List<SysUser> selectUserList(SysUser user);

    /**
     * 校验用户名是否唯一
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE user_name = #{userName} AND del_flag = '0'")
    int checkUserNameUnique(@Param("userName") String userName);

    /**
     * 校验手机号是否唯一
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE phonenumber = #{phonenumber} AND del_flag = '0'")
    int checkPhoneUnique(@Param("phonenumber") String phonenumber);

    /**
     * 校验邮箱是否唯一
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE email = #{email} AND del_flag = '0'")
    int checkEmailUnique(@Param("email") String email);
}
