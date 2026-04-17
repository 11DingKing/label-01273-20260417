package com.recruit.common.enums;

/**
 * 面试状态枚举
 *
 * @author Recruit
 */
public enum InterviewStatus {

    PENDING("0", "待确认"),
    CONFIRMED("1", "已确认"),
    IN_PROGRESS("2", "进行中"),
    COMPLETED("3", "已完成"),
    CANCELLED("4", "已取消");

    private final String code;
    private final String info;

    InterviewStatus(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }

    public static InterviewStatus fromCode(String code) {
        for (InterviewStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
