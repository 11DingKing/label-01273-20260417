package com.recruit.project.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recruit.project.system.domain.SysUserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联数据层
 *
 * @author Recruit
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 通过用户ID删除用户和角色关联
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteUserRoleByUserId(@Param("userId") Long userId);

    /**
     * 批量删除用户和角色关联
     */
    int deleteUserRole(@Param("userIds") Long[] userIds);

    /**
     * 批量新增用户角色信息
     */
    int batchUserRole(@Param("list") List<SysUserRole> userRoleList);

    /**
     * 通过角色ID查询角色使用数量
     */
    int countUserRoleByRoleId(@Param("roleId") Long roleId);
}
