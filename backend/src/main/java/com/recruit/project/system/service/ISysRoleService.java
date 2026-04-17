package com.recruit.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.system.domain.SysRole;

import java.util.List;
import java.util.Set;

/**
 * 角色服务接口
 *
 * @author Recruit
 */
public interface ISysRoleService extends IService<SysRole> {

    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> selectRolesByUserId(Long userId);

    /**
     * 根据用户ID查询角色权限
     */
    Set<String> selectRolePermissionByUserId(Long userId);

    /**
     * 查询所有角色列表
     */
    List<SysRole> selectRoleAll();

    /**
     * 根据用户ID获取角色选择框列表
     */
    List<Long> selectRoleListByUserId(Long userId);

    /**
     * 根据角色Key查询角色
     */
    SysRole selectRoleByRoleKey(String roleKey);

    /**
     * 校验角色名称是否唯一
     */
    boolean checkRoleNameUnique(SysRole role);

    /**
     * 校验角色权限是否唯一
     */
    boolean checkRoleKeyUnique(SysRole role);

    /**
     * 新增角色
     */
    int insertRole(SysRole role);

    /**
     * 修改角色
     */
    int updateRole(SysRole role);

    /**
     * 删除角色
     */
    int deleteRoleByIds(Long[] roleIds);
}
