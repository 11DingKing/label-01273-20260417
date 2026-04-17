package com.recruit.framework.security;

import com.recruit.common.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 自定义权限服务
 * 
 * @author Recruit
 */
@Service("ss")
public class PermissionService {

    /** 所有权限标识 */
    private static final String ALL_PERMISSION = "*:*:*";

    /** 管理员角色权限标识 */
    private static final String SUPER_ADMIN = "admin";

    /**
     * 验证用户是否具有某权限
     * 
     * @param permission 权限字符串
     * @return 是否具有权限
     */
    public boolean hasPermi(String permission) {
        if (StringUtils.isEmpty(permission)) {
            return false;
        }
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null || loginUser.getPermissions() == null) {
                return false;
            }
            Set<String> permissions = loginUser.getPermissions();
            // 检查是否有所有权限
            if (permissions.contains(ALL_PERMISSION)) {
                return true;
            }
            // 检查是否有具体权限
            return permissions.contains(permission);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证用户是否具有某角色
     * 
     * @param role 角色标识
     * @return 是否具有角色
     */
    public boolean hasRole(String role) {
        if (StringUtils.isEmpty(role)) {
            return false;
        }
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null || loginUser.getUser() == null || loginUser.getUser().getRoles() == null) {
                return false;
            }
            // 超级管理员拥有所有角色
            if (loginUser.getUserId() != null && loginUser.getUserId() == 1L) {
                return true;
            }
            return loginUser.getUser().getRoles().stream()
                    .anyMatch(r -> r != null && role.equals(r.getRoleKey()));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 验证用户是否有任意一个权限
     * 
     * @param permissions 权限列表（逗号分隔）
     * @return 是否具有权限
     */
    public boolean hasAnyPermi(String permissions) {
        if (StringUtils.isEmpty(permissions)) {
            return false;
        }
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null || loginUser.getPermissions() == null) {
                return false;
            }
            Set<String> userPerms = loginUser.getPermissions();
            // 检查是否有所有权限
            if (userPerms.contains(ALL_PERMISSION)) {
                return true;
            }
            // 检查是否有任意一个权限
            for (String perm : permissions.split(",")) {
                if (StringUtils.isNotEmpty(perm.trim()) && userPerms.contains(perm.trim())) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
