package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("trace_code")
@Schema(description = "溯源码实体")
public class TraceCode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "唯一溯源码")
    private String code;

    @Schema(description = "二维码URL")
    private String qrCodeUrl;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "是否已使用")
    private Boolean used;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
