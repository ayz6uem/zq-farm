package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zqfarm.entity.enums.Certification;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.entity.enums.FarmType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("farm")
@Schema(description = "农场实体")
public class Farm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "农场ID")
    private Long id;

    @Schema(description = "农场名称")
    private String name;

    @Schema(description = "农场主ID")
    private Long ownerId;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "面积（亩）")
    private BigDecimal area;

    @Schema(description = "农场类型")
    private FarmType farmType;

    @Schema(description = "认证类型")
    private Certification certification;

    @Schema(description = "认证编号")
    private String certificationNo;

    @Schema(description = "认证有效期")
    private LocalDate certificationExpiry;

    @Schema(description = "农场描述")
    private String description;

    @Schema(description = "图片JSON数组")
    private String images;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "状态")
    private FarmStatus status;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    public boolean isApproved() {
        return FarmStatus.APPROVED.equals(status);
    }

    public boolean isPending() {
        return FarmStatus.PENDING.equals(status);
    }

    public boolean isSuspended() {
        return FarmStatus.SUSPENDED.equals(status);
    }
}
