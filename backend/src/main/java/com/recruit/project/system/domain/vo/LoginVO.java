package com.recruit.project.system.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 登录响应VO
 *
 * @author Recruit
 */
@Data
public class LoginVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** token */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String userName;

    /** 昵称 */
    private String nickName;

    /** 头像 */
    private String avatar;

    /** 用户类型 */
    private String userType;

    /** 角色列表 */
    private String[] roles;

    /** 权限列表 */
    private String[] permissions;
}
