package com.example.sens.enums;

public enum ReviewTypeEnum {

    TENANT_TO_OWNER(0, "租客评价房东"),

    OWNER_TO_TENANT(1, "房东评价租客");

    private Integer code;
    private String desc;

    ReviewTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
