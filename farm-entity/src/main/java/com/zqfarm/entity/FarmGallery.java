package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zqfarm.entity.enums.GalleryCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("farm_gallery")
@Schema(description = "农场图库实体")
public class FarmGallery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "图片ID")
    private Long id;

    @Schema(description = "农场ID")
    private Long farmId;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "图片说明")
    private String caption;

    @Schema(description = "分类")
    private GalleryCategory category;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "上传时间")
    private LocalDateTime uploadedAt;
}
