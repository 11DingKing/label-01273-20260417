package com.recruit.common.enums;

/**
 * 职位状态枚举
 *
 * @author Recruit
 */
public enum PositionStatus {

    DRAFT("0", "草稿"),
    PUBLISHED("1", "已发布"),
    OFFLINE("2", "已下架"),
    CLOSED("3", "已关闭");

    private final String code;
    private final String info;

    PositionStatus(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }

    public static PositionStatus fromCode(String code) {
        for (PositionStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
