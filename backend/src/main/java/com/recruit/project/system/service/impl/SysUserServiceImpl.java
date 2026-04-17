package com.recruit.project.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.common.constant.UserConstants;
import com.recruit.common.exception.ServiceException;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.project.system.domain.SysUser;
import com.recruit.project.system.domain.SysUserRole;
import com.recruit.project.system.mapper.SysRoleMapper;
import com.recruit.project.system.mapper.SysUserMapper;
import com.recruit.project.system.mapper.SysUserRoleMapper;
import com.recruit.project.system.service.ISysUserService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户服务实现
 *
 * @author Recruit
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    public SysUserServiceImpl(SysUserMapper userMapper, SysRoleMapper roleMapper, SysUserRoleMapper userRoleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    public SysUser selectUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    @Override
    public SysUser selectUserById(Long userId) {
        SysUser user = userMapper.selectUserById(userId);
        if (user != null) {
            user.setRoles(roleMapper.selectRolesByUserId(userId));
        }
        return user;
    }

    @Override
    public List<SysUser> selectUserList(SysUser user) {
        return userMapper.selectUserList(user);
    }

    @Override
    public boolean checkUserNameUnique(String userName) {
        return userMapper.checkUserNameUnique(userName) == 0;
    }

    @Override
    public boolean checkPhoneUnique(SysUser user) {
        Long userId = user.getUserId() == null ? -1L : user.getUserId();
        SysUser info = lambdaQuery()
                .eq(SysUser::getPhonenumber, user.getPhonenumber())
                .eq(SysUser::getDelFlag, "0")
                .one();
        return info == null || info.getUserId().equals(userId);
    }

    @Override
    public boolean checkEmailUnique(SysUser user) {
        Long userId = user.getUserId() == null ? -1L : user.getUserId();
        SysUser info = lambdaQuery()
                .eq(SysUser::getEmail, user.getEmail())
                .eq(SysUser::getDelFlag, "0")
                .one();
        return info == null || info.getUserId().equals(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUser(SysUser user) {
        // 新增用户信息
        int rows = userMapper.insert(user);
        // 新增用户与角色关联
        insertUserRole(user);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUser(SysUser user) {
        Long userId = user.getUserId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色关联
        insertUserRole(user);
        return userMapper.updateById(user);
    }

    @Override
    public int updateUserStatus(SysUser user) {
        return userMapper.updateById(user);
    }

    @Override
    public int resetPwd(SysUser user) {
        return userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUserByIds(Long[] userIds) {
        for (Long userId : userIds) {
            checkUserAllowed(new SysUser(userId));
            // 删除用户与角色关联
            userRoleMapper.deleteUserRoleByUserId(userId);
        }
        return userMapper.deleteBatchIds(List.of(userIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertUserAuth(Long userId, Long[] roleIds) {
        userRoleMapper.deleteUserRoleByUserId(userId);
        if (roleIds != null && roleIds.length > 0) {
            List<SysUserRole> list = new ArrayList<>();
            for (Long roleId : roleIds) {
                list.add(new SysUserRole(userId, roleId));
            }
            userRoleMapper.batchUserRole(list);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean registerUser(SysUser user, String userType) {
        // 设置用户类型
        user.setUserType(userType);
        user.setStatus("0");
        user.setDelFlag("0");
        // 加密密码
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        
        boolean result = save(user);
        if (result) {
            // 分配角色
            Long roleId;
            if (UserConstants.USER_TYPE_HR.equals(userType)) {
                roleId = roleMapper.selectRoleByRoleKey(UserConstants.HR_ROLE_KEY).getRoleId();
            } else {
                roleId = roleMapper.selectRoleByRoleKey(UserConstants.SEEKER_ROLE_KEY).getRoleId();
            }
            SysUserRole userRole = new SysUserRole(user.getUserId(), roleId);
            userRoleMapper.insert(userRole);
        }
        return result;
    }

    /**
     * 新增用户角色信息
     */
    private void insertUserRole(SysUser user) {
        Long[] roleIds = user.getRoleIds();
        if (roleIds != null && roleIds.length > 0) {
            List<SysUserRole> list = new ArrayList<>();
            for (Long roleId : roleIds) {
                list.add(new SysUserRole(user.getUserId(), roleId));
            }
            if (!list.isEmpty()) {
                userRoleMapper.batchUserRole(list);
            }
        }
    }

    /**
     * 校验用户是否允许操作
     */
    private void checkUserAllowed(SysUser user) {
        if (user.getUserId() != null && user.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }
}
