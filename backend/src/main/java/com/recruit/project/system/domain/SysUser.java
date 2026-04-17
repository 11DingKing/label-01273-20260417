package com.recruit.project.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.recruit.common.core.domain.BaseEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * 用户表 sys_user
 *
 * @author Recruit
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @TableId(type = IdType.AUTO)
    private Long userId;

    /** 用户账号 */
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 2, max = 30, message = "用户账号长度必须在2到30个字符之间")
    private String userName;

    /** 用户昵称 */
    @Size(max = 30, message = "用户昵称长度不能超过30个字符")
    private String nickName;

    /** 用户类型（00系统用户 01HR 02求职者） */
    private String userType;

    /** 用户邮箱 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    /** 手机号码 */
    @Size(max = 11, message = "手机号码长度不能超过11个字符")
    private String phonenumber;

    /** 用户性别（0男 1女 2未知） */
    private String sex;

    /** 头像地址 */
    private String avatar;

    /** 密码 */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /** 帐号状态（0正常 1停用） */
    private String status;

    /** 角色对象 */
    @TableField(exist = false)
    private List<SysRole> roles;

    /** 角色ID列表 */
    @TableField(exist = false)
    private Long[] roleIds;

    /** 角色ID */
    @TableField(exist = false)
    private Long roleId;

    /** 企业ID（HR用户） */
    @TableField(exist = false)
    private Long companyId;

    /** 求职者ID */
    @TableField(exist = false)
    private Long seekerId;

    public SysUser() {
    }

    public SysUser(Long userId) {
        this.userId = userId;
    }

    @JsonIgnore
    public boolean isAdmin() {
        return isAdmin(this.userId);
    }

    public static boolean isAdmin(Long userId) {
        return userId != null && 1L == userId;
    }
}
