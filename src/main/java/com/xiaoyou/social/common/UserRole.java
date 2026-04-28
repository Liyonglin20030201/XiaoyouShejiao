package com.xiaoyou.social.common;

public enum UserRole {
    ADMIN(0, "管理员"),
    USER(1, "普通用户"),
    ALUMNI(2, "认证校友"),
    ENTERPRISE(3, "企业用户");

    private final Integer code;
    private final String name;

    UserRole(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
