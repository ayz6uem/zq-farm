package com.zqfarm.entity.dto;

import com.zqfarm.entity.enums.ProductCategory;
import com.zqfarm.entity.enums.Unit;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "产品DTO")
public class ProductDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "产品ID")
    private Long id;

    @Schema(description = "农场ID")
    private Long farmId;

    @NotBlank(message = "产品名称不能为空")
    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotNull(message = "产品分类不能为空")
    @Schema(description = "产品分类", requiredMode = Schema.RequiredMode.REQUIRED)
    private ProductCategory category;

    @Schema(description = "品种")
    private String variety;

    @Schema(description = "产品描述")
    private String description;

    @Schema(description = "图片URL列表")
    private List<String> imageUrls;

    @NotNull(message = "计量单位不能为空")
    @Schema(description = "计量单位", requiredMode = Schema.RequiredMode.REQUIRED)
    private Unit unit;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    @Schema(description = "单价", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @NotNull(message = "最小起订量不能为空")
    @Min(value = 1, message = "最小起订量必须大于0")
    @Schema(description = "最小起订量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer minOrderQty;

    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    @Schema(description = "库存数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;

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
}
