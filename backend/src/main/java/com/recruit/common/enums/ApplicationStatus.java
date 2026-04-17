package com.recruit.common.enums;

/**
 * 投递状态枚举
 *
 * @author Recruit
 */
public enum ApplicationStatus {

    PENDING("0", "待处理"),
    PASSED("1", "初筛通过"),
    INTERVIEW_INVITED("2", "面试邀请"),
    INTERVIEWING("3", "面试中"),
    HIRED("4", "已录用"),
    REJECTED("5", "不合适");

    private final String code;
    private final String info;

    ApplicationStatus(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }

    public static ApplicationStatus fromCode(String code) {
        for (ApplicationStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
