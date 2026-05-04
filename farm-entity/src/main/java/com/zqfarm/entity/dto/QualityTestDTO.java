package com.zqfarm.entity.dto;

import com.zqfarm.entity.enums.OverallResult;
import com.zqfarm.entity.enums.TestType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "质检报告DTO")
public class QualityTestDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "质检ID")
    private Long id;

    @Schema(description = "产品ID")
    private Long productId;

    @NotNull(message = "检测类型不能为空")
    @Schema(description = "检测类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private TestType testType;

    @Schema(description = "检测项目列表")
    private List<TestItem> testItems;

    @NotNull(message = "检测结果不能为空")
    @Schema(description = "整体结果", requiredMode = Schema.RequiredMode.REQUIRED)
    private OverallResult overallResult;

    @Schema(description = "报告URL")
    private String reportUrl;

    @Schema(description = "检测人")
    private String testedBy;

    @Schema(description = "检测时间")
    private LocalDateTime testedAt;

    @Data
    @Schema(description = "检测项目DTO")
    public static class TestItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "项目名称")
        private String itemName;

        @Schema(description = "检测值")
        private String testValue;

        @Schema(description = "标准值/范围")
        private String standardValue;

        @Schema(description = "检测结果：PASSED/FAILED")
        private String result;

        @Schema(description = "检测方法")
        private String testMethod;
    }
}
