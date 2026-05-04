package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zqfarm.entity.enums.ProductionStage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("production_record")
@Schema(description = "生产记录实体")
public class ProductionRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "生产阶段")
    private ProductionStage stage;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "过程照片JSON数组")
    private String images;

    @Schema(description = "记录日期")
    private LocalDate recordDate;

    @Schema(description = "操作员名称")
    private String operatorName;

    @Schema(description = "投入品JSON")
    private String inputs;

    @Schema(description = "天气情况")
    private String weather;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
