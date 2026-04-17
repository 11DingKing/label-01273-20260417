package com.recruit.framework.security;

import com.recruit.common.enums.UserStatus;
import com.recruit.common.exception.ServiceException;
import com.recruit.project.system.domain.SysUser;
import com.recruit.project.system.service.ISysMenuService;
import com.recruit.project.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * 用户验证处理
 *
 * @author Recruit
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private final ISysUserService userService;
    private final ISysMenuService menuService;

    public UserDetailsServiceImpl(ISysUserService userService, ISysMenuService menuService) {
        this.userService = userService;
        this.menuService = menuService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userService.selectUserByUserName(username);
        if (user == null) {
            log.info("登录用户：{} 不存在.", username);
            throw new ServiceException("用户不存在或密码错误");
        } else if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            log.info("登录用户：{} 已被删除.", username);
            throw new ServiceException("对不起，您的账号已被删除");
        } else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用.", username);
            throw new ServiceException("对不起，您的账号已停用");
        }

        return createLoginUser(user);
    }

    public UserDetails createLoginUser(SysUser user) {
        Set<String> permissions = new HashSet<>();
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            permissions.add("*:*:*");
        } else {
            permissions = menuService.selectMenuPermsByUserId(user.getUserId());
        }
        return new LoginUser(user.getUserId(), user, permissions);
    }
}
