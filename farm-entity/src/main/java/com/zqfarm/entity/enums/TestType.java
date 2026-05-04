package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "检测类型")
public enum TestType {

    PESTICIDE_RESIDUE("农药残留检测"),
    HEAVY_METAL("重金属检测"),
    MICROBE("微生物检测"),
    NUTRITION("营养成分检测");

    private final String description;

    TestType(String description) {
        this.description = description;
    }

    public static TestType fromValue(String value) {
        for (TestType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return NUTRITION;
    }
}
