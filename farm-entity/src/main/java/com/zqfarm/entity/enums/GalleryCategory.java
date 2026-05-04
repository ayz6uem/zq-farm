package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "图库分类")
public enum GalleryCategory {

    FIELD("田间实景"),
    EQUIPMENT("设备设施"),
    HARVEST("收获场景"),
    TEAM("团队风采");

    private final String description;

    GalleryCategory(String description) {
        this.description = description;
    }

    public static GalleryCategory fromValue(String value) {
        for (GalleryCategory category : values()) {
            if (category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        return FIELD;
    }
}
