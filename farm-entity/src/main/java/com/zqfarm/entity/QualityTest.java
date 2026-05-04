package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zqfarm.entity.enums.OverallResult;
import com.zqfarm.entity.enums.TestType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("quality_test")
@Schema(description = "质检报告实体")
public class QualityTest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "质检ID")
    private Long id;

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "检测类型")
    private TestType testType;

    @Schema(description = "检测项目及结果JSON")
    private String testItems;

    @Schema(description = "整体结果")
    private OverallResult overallResult;

    @Schema(description = "报告URL")
    private String reportUrl;

    @Schema(description = "检测人")
    private String testedBy;

    @Schema(description = "检测时间")
    private LocalDateTime testedAt;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    public boolean isPassed() {
        return OverallResult.PASSED.equals(overallResult);
    }
}
