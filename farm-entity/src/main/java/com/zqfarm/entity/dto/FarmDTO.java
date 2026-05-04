package com.zqfarm.entity.dto;

import com.zqfarm.entity.enums.Certification;
import com.zqfarm.entity.enums.FarmType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "农场DTO")
public class FarmDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "农场ID")
    private Long id;

    @NotBlank(message = "农场名称不能为空")
    @Schema(description = "农场名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "农场主ID")
    private Long ownerId;

    @NotBlank(message = "详细地址不能为空")
    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String address;

    @NotBlank(message = "省份不能为空")
    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED)
    private String province;

    @NotBlank(message = "城市不能为空")
    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED)
    private String city;

    @NotNull(message = "农场面积不能为空")
    @Schema(description = "面积（亩）", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal area;

    @NotNull(message = "农场类型不能为空")
    @Schema(description = "农场类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private FarmType farmType;

    @Schema(description = "认证类型")
    private Certification certification;

    @Schema(description = "认证编号")
    private String certificationNo;

    @Schema(description = "认证有效期")
    private LocalDate certificationExpiry;

    @Schema(description = "农场描述")
    private String description;

    @Schema(description = "图片URL列表")
    private List<String> imageUrls;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;
}
