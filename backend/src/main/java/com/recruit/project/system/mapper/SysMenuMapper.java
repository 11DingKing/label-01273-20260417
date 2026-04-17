package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询菜单
     */
    List<SysMenu> selectMenuTreeByUserId(@Param("userId") Long userId);

    /**
     * 查询所有菜单
     */
    List<SysMenu> selectMenuTreeAll();

    /**
     * 根据角色ID查询菜单
     */
    List<SysMenu> selectMenuListByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID查询权限
     */
    List<String> selectMenuPermsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询权限
     */
    List<String> selectMenuPermsByRoleId(@Param("roleId") Long roleId);
}
