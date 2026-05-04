package com.zqfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "溯源查询结果DTO")
public class TraceDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "溯源码")
    private String traceCode;

    @Schema(description = "产品信息")
    private ProductInfo product;

    @Schema(description = "农场信息")
    private FarmInfo farm;

    @Schema(description = "生产记录时间线")
    private List<ProductionRecordInfo> productionRecords;

    @Schema(description = "质检报告列表")
    private List<QualityTestInfo> qualityTests;

    @Schema(description = "溯源时间线")
    private List<TimelineItem> timeline;

    @Schema(description = "生成时间")
    private LocalDateTime queryTime;

    @Data
    @Schema(description = "溯源产品信息")
    public static class ProductInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "产品ID")
        private Long id;

        @Schema(description = "产品名称")
        private String name;

        @Schema(description = "产品分类")
        private String category;

        @Schema(description = "品种")
        private String variety;

        @Schema(description = "描述")
        private String description;

        @Schema(description = "图片列表")
        private List<String> images;

        @Schema(description = "计量单位")
        private String unit;

        @Schema(description = "单价")
        private BigDecimal price;

        @Schema(description = "产地详情")
        private String origin;

        @Schema(description = "种植/养殖日期")
        private LocalDate plantingDate;

        @Schema(description = "收获日期")
        private LocalDate harvestDate;

        @Schema(description = "批次号")
        private String batchNo;
    }

    @Data
    @Schema(description = "溯源农场信息")
    public static class FarmInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "农场ID")
        private Long id;

        @Schema(description = "农场名称")
        private String name;

        @Schema(description = "详细地址")
        private String address;

        @Schema(description = "省份")
        private String province;

        @Schema(description = "城市")
        private String city;

        @Schema(description = "面积（亩）")
        private BigDecimal area;

        @Schema(description = "农场类型")
        private String farmType;

        @Schema(description = "认证类型")
        private String certification;

        @Schema(description = "认证编号")
        private String certificationNo;

        @Schema(description = "认证有效期")
        private LocalDate certificationExpiry;

        @Schema(description = "描述")
        private String description;

        @Schema(description = "图片列表")
        private List<String> images;

        @Schema(description = "纬度")
        private BigDecimal latitude;

        @Schema(description = "经度")
        private BigDecimal longitude;
    }

    @Data
    @Schema(description = "生产记录信息")
    public static class ProductionRecordInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "记录ID")
        private Long id;

        @Schema(description = "生产阶段")
        private String stage;

        @Schema(description = "描述")
        private String description;

        @Schema(description = "图片列表")
        private List<String> images;

        @Schema(description = "记录日期")
        private LocalDate recordDate;

        @Schema(description = "操作员名称")
        private String operatorName;

        @Schema(description = "投入品")
        private String inputs;

        @Schema(description = "天气")
        private String weather;
    }

    @Data
    @Schema(description = "质检报告信息")
    public static class QualityTestInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "质检ID")
        private Long id;

        @Schema(description = "检测类型")
        private String testType;

        @Schema(description = "检测项目")
        private String testItems;

        @Schema(description = "整体结果")
        private String overallResult;

        @Schema(description = "报告URL")
        private String reportUrl;

        @Schema(description = "检测人")
        private String testedBy;

        @Schema(description = "检测时间")
        private LocalDateTime testedAt;
    }

    @Data
    @Schema(description = "溯源时间线项")
    public static class TimelineItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "时间")
        private LocalDateTime time;

        @Schema(description = "事件类型")
        private String type;

        @Schema(description = "事件描述")
        private String description;

        @Schema(description = "图片列表")
        private List<String> images;

        @Schema(description = "排序")
        private Integer sort;
    }
}
