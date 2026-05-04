package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "农场类型")
public enum FarmType {

    CROP("粮食作物"),
    FRUIT("水果种植"),
    VEGETABLE("蔬菜种植"),
    LIVESTOCK("畜禽养殖"),
    AQUACULTURE("水产养殖"),
    TEA("茶叶种植");

    private final String description;

    FarmType(String description) {
        this.description = description;
    }

    public static FarmType fromValue(String value) {
        for (FarmType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的农场类型: " + value);
    }
}
