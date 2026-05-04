package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "计量单位")
public enum Unit {

    KG("千克"),
    JIN("斤"),
    BOX("箱"),
    PIECE("件");

    private final String description;

    Unit(String description) {
        this.description = description;
    }

    public static Unit fromValue(String value) {
        for (Unit unit : values()) {
            if (unit.name().equalsIgnoreCase(value)) {
                return unit;
            }
        }
        return KG;
    }
}
