package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zqfarm.entity.enums.ProductCategory;
import com.zqfarm.entity.enums.ProductStatus;
import com.zqfarm.entity.enums.Unit;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("product")
@Schema(description = "产品实体")
public class Product implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "产品ID")
    private Long id;

    @Schema(description = "农场ID")
    private Long farmId;

    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "产品分类")
    private ProductCategory category;

    @Schema(description = "品种")
    private String variety;

    @Schema(description = "产品描述")
    private String description;

    @Schema(description = "图片JSON数组")
    private String images;

    @Schema(description = "计量单位")
    private Unit unit;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "最小起订量")
    private Integer minOrderQty;

    @Schema(description = "库存数量")
    private Integer stock;

    @Schema(description = "已售数量")
    private Integer soldQuantity;

    @Schema(description = "保质期（天）")
    private Integer shelfLifeDays;

    @Schema(description = "存储方式")
    private String storageMethod;

    @Schema(description = "产地详情")
    private String origin;

    @Schema(description = "种植/养殖日期")
    private LocalDate plantingDate;

    @Schema(description = "收获日期")
    private LocalDate harvestDate;

    @Schema(description = "产品状态")
    private ProductStatus status;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    public boolean isOnSale() {
        return ProductStatus.ON_SALE.equals(status);
    }

    public boolean hasStock() {
        return stock != null && stock > 0;
    }

    public boolean canBeListed() {
        return ProductStatus.OFF_SHELF.equals(status);
    }

    public boolean sufficientStock(Integer quantity) {
        return stock != null && stock >= quantity;
    }
}
