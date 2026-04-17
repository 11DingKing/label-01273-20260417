package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysRoleMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    /**
     * 通过角色ID删除角色和菜单关联
     */
    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    int deleteRoleMenuByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量删除角色菜单关联信息
     */
    int deleteRoleMenu(@Param("roleIds") Long[] roleIds);

    /**
     * 批量新增角色菜单信息
     */
    int batchRoleMenu(@Param("list") List<SysRoleMenu> roleMenuList);
}
