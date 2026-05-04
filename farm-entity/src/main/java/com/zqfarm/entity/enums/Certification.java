package com.zqfarm.entity.enums;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@Schema(description = "认证类型")
public enum Certification {

    ORGANIC("有机认证"),
    GREEN("绿色食品认证"),
    GEA_FREE("地理标志认证"),
    NONE("无认证");

    private final String description;

    Certification(String description) {
        this.description = description;
    }

    public static Certification fromValue(String value) {
        for (Certification cert : values()) {
            if (cert.name().equalsIgnoreCase(value)) {
                return cert;
            }
        }
        return NONE;
    }
}
