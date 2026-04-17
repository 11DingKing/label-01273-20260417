package com.recruit.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.system.domain.SysMenu;
import com.recruit.project.system.domain.vo.RouterVO;

import java.util.List;
import java.util.Set;

/**
 * 菜单服务接口
 *
 * @author Recruit
 */
public interface ISysMenuService extends IService<SysMenu> {

    /**
     * 根据用户ID查询菜单
     */
    List<SysMenu> selectMenuTreeByUserId(Long userId);

    /**
     * 根据用户ID查询权限
     */
    Set<String> selectMenuPermsByUserId(Long userId);

    /**
     * 根据角色ID查询菜单
     */
    List<SysMenu> selectMenuListByRoleId(Long roleId);

    /**
     * 构建前端路由
     */
    List<RouterVO> buildMenus(List<SysMenu> menus);

    /**
     * 构建前端所需要树结构
     */
    List<SysMenu> buildMenuTree(List<SysMenu> menus);

    /**
     * 查询菜单列表
     */
    List<SysMenu> selectMenuList(SysMenu menu, Long userId);

    /**
     * 新增菜单
     */
    int insertMenu(SysMenu menu);

    /**
     * 修改菜单
     */
    int updateMenu(SysMenu menu);

    /**
     * 删除菜单
     */
    int deleteMenuById(Long menuId);
}
