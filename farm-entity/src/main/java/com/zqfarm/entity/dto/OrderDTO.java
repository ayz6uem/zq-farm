package com.zqfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "订单DTO")
public class OrderDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @NotBlank(message = "收货人姓名不能为空")
    @Schema(description = "收货人姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String customerName;

    @NotBlank(message = "收货人电话不能为空")
    @Schema(description = "收货人电话", requiredMode = Schema.RequiredMode.REQUIRED)
    private String customerPhone;

    @NotNull(message = "收货地址不能为空")
    @Schema(description = "收货地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private ShippingAddressDTO shippingAddress;

    @NotEmpty(message = "商品明细不能为空")
    @Schema(description = "商品明细", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<OrderItemDTO> items;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal shippingFee;

    @Schema(description = "订单状态")
    private String status;

    @Schema(description = "物流单号")
    private String trackingNo;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Data
    @Schema(description = "收货地址DTO")
    public static class ShippingAddressDTO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @NotBlank(message = "省份不能为空")
        @Schema(description = "省份")
        private String province;

        @NotBlank(message = "城市不能为空")
        @Schema(description = "城市")
        private String city;

        @NotBlank(message = "区县不能为空")
        @Schema(description = "区县")
        private String district;

        @NotBlank(message = "详细地址不能为空")
        @Schema(description = "详细地址")
        private String detail;
    }

    @Data
    @Schema(description = "订单商品明细DTO")
    public static class OrderItemDTO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @NotNull(message = "产品ID不能为空")
        @Schema(description = "产品ID")
        private Long productId;

        @Schema(description = "产品名称")
        private String productName;

        @Schema(description = "产品图片")
        private String productImage;

        @Schema(description = "单价")
        private BigDecimal price;

        @NotNull(message = "购买数量不能为空")
        @Schema(description = "购买数量")
        private Integer quantity;

        @Schema(description = "小计金额")
        private BigDecimal subtotal;
    }
}
