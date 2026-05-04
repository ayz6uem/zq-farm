package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "产品状态")
public enum ProductStatus {

    PRE_SALE("预售"),
    ON_SALE("在售"),
    SOLD_OUT("售罄"),
    OFF_SHELF("下架");

    private final String description;

    ProductStatus(String description) {
        this.description = description;
    }

    public static ProductStatus fromValue(String value) {
        for (ProductStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return OFF_SHELF;
    }
}
