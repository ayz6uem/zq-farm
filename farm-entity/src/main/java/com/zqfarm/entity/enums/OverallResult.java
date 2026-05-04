package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "检测结果")
public enum OverallResult {

    PASSED("合格"),
    FAILED("不合格");

    private final String description;

    OverallResult(String description) {
        this.description = description;
    }

    public static OverallResult fromValue(String value) {
        for (OverallResult result : values()) {
            if (result.name().equalsIgnoreCase(value)) {
                return result;
            }
        }
        return FAILED;
    }
}
