package com.recruit.project.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.common.exception.ServiceException;
import com.recruit.project.system.domain.SysRole;
import com.recruit.project.system.domain.SysRoleMenu;
import com.recruit.project.system.mapper.SysRoleMapper;
import com.recruit.project.system.mapper.SysRoleMenuMapper;
import com.recruit.project.system.mapper.SysUserRoleMapper;
import com.recruit.project.system.service.ISysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 角色服务实现
 *
 * @author Recruit
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;

    public SysRoleServiceImpl(SysRoleMapper roleMapper, SysRoleMenuMapper roleMenuMapper, SysUserRoleMapper userRoleMapper) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
    }

    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        List<SysRole> userRoles = roleMapper.selectRolesByUserId(userId);
        List<SysRole> roles = selectRoleAll();
        for (SysRole role : roles) {
            for (SysRole userRole : userRoles) {
                if (role.getRoleId().equals(userRole.getRoleId())) {
                    role.setStatus("0");
                    break;
                }
            }
        }
        return roles;
    }

    @Override
    public Set<String> selectRolePermissionByUserId(Long userId) {
        List<SysRole> perms = roleMapper.selectRolesByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRole perm : perms) {
            if (perm != null) {
                permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }

    @Override
    public List<SysRole> selectRoleAll() {
        return roleMapper.selectRoleAll();
    }

    @Override
    public List<Long> selectRoleListByUserId(Long userId) {
        return roleMapper.selectRoleListByUserId(userId);
    }

    @Override
    public SysRole selectRoleByRoleKey(String roleKey) {
        return roleMapper.selectRoleByRoleKey(roleKey);
    }

    @Override
    public boolean checkRoleNameUnique(SysRole role) {
        Long roleId = role.getRoleId() == null ? -1L : role.getRoleId();
        SysRole info = lambdaQuery()
                .eq(SysRole::getRoleName, role.getRoleName())
                .eq(SysRole::getDelFlag, "0")
                .one();
        return info == null || info.getRoleId().equals(roleId);
    }

    @Override
    public boolean checkRoleKeyUnique(SysRole role) {
        Long roleId = role.getRoleId() == null ? -1L : role.getRoleId();
        SysRole info = lambdaQuery()
                .eq(SysRole::getRoleKey, role.getRoleKey())
                .eq(SysRole::getDelFlag, "0")
                .one();
        return info == null || info.getRoleId().equals(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRole(SysRole role) {
        // 新增角色信息
        int rows = roleMapper.insert(role);
        // 新增角色与菜单关联
        insertRoleMenu(role);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRole(SysRole role) {
        // 修改角色信息
        roleMapper.updateById(role);
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(role.getRoleId());
        // 新增角色与菜单关联
        return insertRoleMenu(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteRoleByIds(Long[] roleIds) {
        for (Long roleId : roleIds) {
            checkRoleAllowed(new SysRole(roleId));
            SysRole role = getById(roleId);
            if (userRoleMapper.countUserRoleByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("角色[%s]已分配,不能删除", role.getRoleName()));
            }
        }
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenu(roleIds);
        return roleMapper.deleteBatchIds(List.of(roleIds));
    }

    /**
     * 新增角色菜单信息
     */
    private int insertRoleMenu(SysRole role) {
        int rows = 1;
        Long[] menuIds = role.getMenuIds();
        if (menuIds != null && menuIds.length > 0) {
            List<SysRoleMenu> list = new ArrayList<>();
            for (Long menuId : menuIds) {
                list.add(new SysRoleMenu(role.getRoleId(), menuId));
            }
            if (!list.isEmpty()) {
                rows = roleMenuMapper.batchRoleMenu(list);
            }
        }
        return rows;
    }

    /**
     * 校验角色是否允许操作
     */
    private void checkRoleAllowed(SysRole role) {
        if (role.getRoleId() != null && role.isAdmin()) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }
}
