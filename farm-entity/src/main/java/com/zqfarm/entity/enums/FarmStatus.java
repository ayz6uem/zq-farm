package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "农场状态")
public enum FarmStatus {

    PENDING("待审核"),
    APPROVED("已通过"),
    SUSPENDED("已暂停");

    private final String description;

    FarmStatus(String description) {
        this.description = description;
    }

    public static FarmStatus fromValue(String value) {
        for (FarmStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return PENDING;
    }
}
