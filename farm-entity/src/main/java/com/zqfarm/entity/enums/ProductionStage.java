package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "生产阶段")
public enum ProductionStage {

    PLANTING("种植/播种"),
    GROWING("生长管理"),
    FERTILIZING("施肥"),
    PEST_CONTROL("病虫害防治"),
    HARVESTING("收获"),
    PACKAGING("包装");

    private final String description;

    ProductionStage(String description) {
        this.description = description;
    }

    public static ProductionStage fromValue(String value) {
        for (ProductionStage stage : values()) {
            if (stage.name().equalsIgnoreCase(value)) {
                return stage;
            }
        }
        return GROWING;
    }
}
