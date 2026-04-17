package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 根据用户ID查询角色
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * 根据角色Key查询角色
     */
    @Select("SELECT * FROM sys_role WHERE role_key = #{roleKey} AND del_flag = '0'")
    SysRole selectRoleByRoleKey(@Param("roleKey") String roleKey);

    /**
     * 查询所有角色
     */
    List<SysRole> selectRoleAll();

    /**
     * 根据用户ID获取角色选择框列表
     */
    List<Long> selectRoleListByUserId(@Param("userId") Long userId);

    /**
     * 校验角色名称是否唯一
     */
    @Select("SELECT COUNT(*) FROM sys_role WHERE role_name = #{roleName} AND del_flag = '0'")
    int checkRoleNameUnique(@Param("roleName") String roleName);

    /**
     * 校验角色权限是否唯一
     */
    @Select("SELECT COUNT(*) FROM sys_role WHERE role_key = #{roleKey} AND del_flag = '0'")
    int checkRoleKeyUnique(@Param("roleKey") String roleKey);
}
