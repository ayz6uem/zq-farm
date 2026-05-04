package com.zqfarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zqfarm.entity.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("customer_order")
@Schema(description = "订单实体")
public class CustomerOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户姓名")
    private String customerName;

    @Schema(description = "客户电话")
    private String customerPhone;

    @Schema(description = "收货地址JSON")
    private String shippingAddress;

    @Schema(description = "商品明细JSON")
    private String items;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal shippingFee;

    @Schema(description = "订单状态")
    private OrderStatus status;

    @Schema(description = "物流单号")
    private String trackingNo;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "是否已评价")
    private Boolean reviewed;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "发货时间")
    private LocalDateTime shippedAt;

    @Schema(description = "收货时间")
    private LocalDateTime deliveredAt;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    public boolean canConfirm() {
        return OrderStatus.PENDING.equals(status);
    }

    public boolean canShip() {
        return OrderStatus.CONFIRMED.equals(status) || OrderStatus.PACKING.equals(status);
    }

    public boolean canDeliver() {
        return OrderStatus.SHIPPED.equals(status);
    }

    public boolean canCancel() {
        return OrderStatus.PENDING.equals(status) || OrderStatus.CONFIRMED.equals(status) || OrderStatus.PACKING.equals(status);
    }

    public boolean canReview() {
        return OrderStatus.DELIVERED.equals(status) && Boolean.FALSE.equals(reviewed);
    }
}
