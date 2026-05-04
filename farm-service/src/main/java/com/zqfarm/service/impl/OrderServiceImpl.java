package com.zqfarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.CustomerOrderMapper;
import com.zqfarm.dao.mapper.OrderReviewMapper;
import com.zqfarm.entity.CustomerOrder;
import com.zqfarm.entity.OrderReview;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.dto.OrderDTO;
import com.zqfarm.entity.enums.OrderStatus;
import com.zqfarm.entity.enums.ProductStatus;
import com.zqfarm.service.OrderService;
import com.zqfarm.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<CustomerOrderMapper, CustomerOrder> implements OrderService {

    private final ProductService productService;
    private final OrderReviewMapper orderReviewMapper;

    private static final String ORDER_PREFIX = "ORD";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerOrder createOrder(OrderDTO orderDTO, Long customerId) {
        log.info("开始创建订单: customerId={}", customerId);

        List<OrderDTO.OrderItemDTO> items = orderDTO.getItems();
        if (items == null || items.isEmpty()) {
            throw BusinessException.of("订单商品不能为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Product> productsToUpdate = new ArrayList<>();
        List<OrderDTO.OrderItemDTO> processedItems = new ArrayList<>();

        for (OrderDTO.OrderItemDTO item : items) {
            Product product = productService.getProductById(item.getProductId());

            if (!ProductStatus.ON_SALE.equals(product.getStatus())) {
                throw BusinessException.of("产品 " + product.getName() + " 不在销售状态");
            }

            if (!product.sufficientStock(item.getQuantity())) {
                throw BusinessException.of("产品 " + product.getName() + " 库存不足");
            }

            if (item.getQuantity() < product.getMinOrderQty()) {
                throw BusinessException.of("产品 " + product.getName() + " 最小起订量为 " + product.getMinOrderQty());
            }

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderDTO.OrderItemDTO processedItem = new OrderDTO.OrderItemDTO();
            BeanUtil.copyProperties(item, processedItem);
            processedItem.setProductName(product.getName());
            processedItem.setPrice(product.getPrice());
            processedItem.setSubtotal(subtotal);
            if (product.getImages() != null && !product.getImages().isEmpty()) {
                List<String> images = JSONUtil.toList(product.getImages(), String.class);
                if (!images.isEmpty()) {
                    processedItem.setProductImage(images.get(0));
                }
            }
            processedItems.add(processedItem);
            productsToUpdate.add(product);
        }

        for (int i = 0; i < items.size(); i++) {
            productService.decreaseStock(items.get(i).getProductId(), items.get(i).getQuantity());
        }

        CustomerOrder order = new CustomerOrder();
        order.setOrderNo(generateOrderNo());
        order.setCustomerId(customerId);
        order.setCustomerName(orderDTO.getCustomerName());
        order.setCustomerPhone(orderDTO.getCustomerPhone());
        order.setShippingAddress(JSONUtil.toJsonStr(orderDTO.getShippingAddress()));
        order.setItems(JSONUtil.toJsonStr(processedItems));
        order.setTotalAmount(totalAmount);
        order.setShippingFee(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING);
        order.setReviewed(false);

        this.save(order);
        log.info("订单创建成功: orderNo={}, totalAmount={}", order.getOrderNo(), totalAmount);
        return order;
    }

    @Override
    public CustomerOrder getOrderById(Long orderId) {
        CustomerOrder order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        return order;
    }

    @Override
    public CustomerOrder getOrderByNo(String orderNo) {
        return baseMapper.findByOrderNo(orderNo)
                .orElseThrow(() -> BusinessException.of(404, "订单不存在"));
    }

    @Override
    public Page<CustomerOrder> getCustomerOrders(Long customerId, int pageNum, int pageSize, String status) {
        Page<CustomerOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CustomerOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerOrder::getCustomerId, customerId);

        if (status != null && !status.isEmpty()) {
            try {
                wrapper.eq(CustomerOrder::getStatus, OrderStatus.fromValue(status));
            } catch (IllegalArgumentException e) {
                log.warn("无效的订单状态: {}", status);
            }
        }

        wrapper.orderByDesc(CustomerOrder::getCreatedAt);
        return this.page(page, wrapper);
    }

    @Override
    public Page<CustomerOrder> getFarmOrders(Long farmId, int pageNum, int pageSize, String status) {
        Page<CustomerOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CustomerOrder> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            try {
                wrapper.eq(CustomerOrder::getStatus, OrderStatus.fromValue(status));
            } catch (IllegalArgumentException e) {
                log.warn("无效的订单状态: {}", status);
            }
        }

        wrapper.orderByDesc(CustomerOrder::getCreatedAt);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerOrder confirmOrder(Long orderId) {
        CustomerOrder order = getOrderById(orderId);

        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw BusinessException.of("该订单不在待确认状态");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        this.updateById(order);
        log.info("订单确认: orderId={}", orderId);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerOrder shipOrder(Long orderId, String trackingNo, String logisticsCompany) {
        CustomerOrder order = getOrderById(orderId);

        if (!OrderStatus.CONFIRMED.equals(order.getStatus()) && !OrderStatus.PACKING.equals(order.getStatus())) {
            throw BusinessException.of("该订单不在可发货状态");
        }

        order.setStatus(OrderStatus.SHIPPED);
        order.setTrackingNo(trackingNo);
        order.setLogisticsCompany(logisticsCompany);
        order.setShippedAt(LocalDateTime.now());
        this.updateById(order);
        log.info("订单发货: orderId={}, trackingNo={}", orderId, trackingNo);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerOrder deliverOrder(Long orderId) {
        CustomerOrder order = getOrderById(orderId);

        if (!OrderStatus.SHIPPED.equals(order.getStatus())) {
            throw BusinessException.of("该订单不在运输中状态");
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());
        this.updateById(order);
        log.info("订单收货: orderId={}", orderId);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerOrder cancelOrder(Long orderId, Long operatorId) {
        CustomerOrder order = getOrderById(orderId);

        if (!OrderStatus.PENDING.equals(order.getStatus()) &&
            !OrderStatus.CONFIRMED.equals(order.getStatus()) &&
            !OrderStatus.PACKING.equals(order.getStatus())) {
            throw BusinessException.of("该订单无法取消");
        }

        String itemsJson = order.getItems();
        if (itemsJson != null && !itemsJson.isEmpty()) {
            List<OrderDTO.OrderItemDTO> items = JSONUtil.toList(itemsJson, OrderDTO.OrderItemDTO.class);
            for (OrderDTO.OrderItemDTO item : items) {
                productService.increaseStock(item.getProductId(), item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        this.updateById(order);
        log.info("订单取消: orderId={}, operatorId={}", orderId, operatorId);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewOrder(Long orderId, Long customerId, Integer rating, String content, String images) {
        CustomerOrder order = getOrderById(orderId);

        if (!order.getCustomerId().equals(customerId)) {
            throw BusinessException.of(403, "无权限评价此订单");
        }

        if (!OrderStatus.DELIVERED.equals(order.getStatus())) {
            throw BusinessException.of("只有已收货的订单才能评价");
        }

        if (Boolean.TRUE.equals(order.getReviewed())) {
            throw BusinessException.of("该订单已评价");
        }

        if (rating == null || rating < 1 || rating > 5) {
            throw BusinessException.of("评分必须在1-5之间");
        }

        OrderReview review = new OrderReview();
        review.setOrderId(orderId);
        review.setCustomerId(customerId);
        review.setRating(rating);
        review.setContent(content);
        review.setImages(images);
        orderReviewMapper.insert(review);

        order.setReviewed(true);
        this.updateById(order);
        log.info("订单评价完成: orderId={}, rating={}", orderId, rating);
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = IdUtil.simpleUUID().substring(0, 6).toUpperCase();
        return ORDER_PREFIX + timestamp + random;
    }
}
