package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "产品分类")
public enum ProductCategory {

    GRAIN("粮食"),
    FRUIT("水果"),
    VEGETABLE("蔬菜"),
    MEAT("肉类"),
    SEAFOOD("海鲜"),
    DAIRY("乳制品"),
    TEA("茶叶"),
    HONEY("蜂蜜"),
    OTHER("其他");

    private final String description;

    ProductCategory(String description) {
        this.description = description;
    }

    public static ProductCategory fromValue(String value) {
        for (ProductCategory category : values()) {
            if (category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        return OTHER;
    }
}
