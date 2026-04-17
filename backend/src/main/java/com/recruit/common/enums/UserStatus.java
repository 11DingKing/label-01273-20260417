package com.recruit.common.enums;

/**
 * 用户状态枚举
 *
 * @author Recruit
 */
public enum UserStatus {

    OK("0", "正常"),
    DISABLE("1", "停用"),
    DELETED("1", "删除"); // del_flag=1表示删除

    private final String code;
    private final String info;

    UserStatus(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
