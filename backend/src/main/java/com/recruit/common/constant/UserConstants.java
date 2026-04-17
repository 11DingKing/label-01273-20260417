package com.recruit.common.constant;

/**
 * 用户常量
 *
 * @author Recruit
 */
public class UserConstants {

    /** 平台内系统用户的唯一标志 */
    public static final String SYS_USER = "SYS_USER";

    /** 正常状态 */
    public static final String NORMAL = "0";

    /** 异常状态 */
    public static final String EXCEPTION = "1";

    /** 用户封禁状态 */
    public static final String USER_DISABLE = "1";

    /** 角色封禁状态 */
    public static final String ROLE_DISABLE = "1";

    /** 唯一标识 */
    public static final String UNIQUE = "0";

    /** 非唯一标识 */
    public static final String NOT_UNIQUE = "1";

    /** 用户名长度限制 */
    public static final int USERNAME_MIN_LENGTH = 2;
    public static final int USERNAME_MAX_LENGTH = 20;

    /** 密码长度限制 */
    public static final int PASSWORD_MIN_LENGTH = 5;
    public static final int PASSWORD_MAX_LENGTH = 20;

    /** 管理员ID */
    public static final Long ADMIN_ID = 1L;

    /** 管理员角色Key */
    public static final String ADMIN_ROLE_KEY = "admin";

    /** HR角色Key */
    public static final String HR_ROLE_KEY = "hr";

    /** 求职者角色Key */
    public static final String SEEKER_ROLE_KEY = "seeker";

    /** 用户类型 - 系统用户 */
    public static final String USER_TYPE_SYS = "00";

    /** 用户类型 - HR */
    public static final String USER_TYPE_HR = "01";

    /** 用户类型 - 求职者 */
    public static final String USER_TYPE_SEEKER = "02";
}
