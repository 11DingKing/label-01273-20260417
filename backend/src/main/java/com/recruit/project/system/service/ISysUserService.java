package com.recruit.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.system.domain.SysUser;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author Recruit
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser selectUserByUserName(String userName);

    /**
     * 根据用户ID查询用户
     */
    SysUser selectUserById(Long userId);

    /**
     * 根据条件查询用户列表
     */
    List<SysUser> selectUserList(SysUser user);

    /**
     * 校验用户名是否唯一
     */
    boolean checkUserNameUnique(String userName);

    /**
     * 校验手机号是否唯一
     */
    boolean checkPhoneUnique(SysUser user);

    /**
     * 校验邮箱是否唯一
     */
    boolean checkEmailUnique(SysUser user);

    /**
     * 新增用户
     */
    int insertUser(SysUser user);

    /**
     * 修改用户
     */
    int updateUser(SysUser user);

    /**
     * 修改用户状态
     */
    int updateUserStatus(SysUser user);

    /**
     * 重置密码
     */
    int resetPwd(SysUser user);

    /**
     * 删除用户
     */
    int deleteUserByIds(Long[] userIds);

    /**
     * 用户授权角色
     */
    void insertUserAuth(Long userId, Long[] roleIds);

    /**
     * 注册用户
     */
    boolean registerUser(SysUser user, String userType);
}
