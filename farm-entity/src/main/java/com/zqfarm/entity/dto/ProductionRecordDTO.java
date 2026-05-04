package com.zqfarm.entity.dto;

import com.zqfarm.entity.enums.ProductionStage;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "生产记录DTO")
public class ProductionRecordDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "产品ID")
    private Long productId;

    @NotNull(message = "生产阶段不能为空")
    @Schema(description = "生产阶段", requiredMode = Schema.RequiredMode.REQUIRED)
    private ProductionStage stage;

    @NotBlank(message = "描述不能为空")
    @Schema(description = "描述", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "过程照片URL列表")
    private List<String> imageUrls;

    @NotNull(message = "记录日期不能为空")
    @Schema(description = "记录日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate recordDate;

    @Schema(description = "操作员名称")
    private String operatorName;

    @Schema(description = "投入品列表")
    private List<InputItem> inputs;

    @Schema(description = "天气情况")
    private String weather;

    @Data
    @Schema(description = "投入品DTO")
    public static class InputItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "投入品名称")
        private String name;

        @Schema(description = "类型（肥料/农药等）")
        private String type;

        @Schema(description = "用量")
        private String amount;

        @Schema(description = "使用时间")
        private String useTime;
    }
}
