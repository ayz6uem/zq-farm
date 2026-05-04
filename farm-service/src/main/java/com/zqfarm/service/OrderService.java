package com.zqfarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.entity.CustomerOrder;
import com.zqfarm.entity.dto.OrderDTO;

public interface OrderService {

    CustomerOrder createOrder(OrderDTO orderDTO, Long customerId);

    CustomerOrder getOrderById(Long orderId);

    CustomerOrder getOrderByNo(String orderNo);

    Page<CustomerOrder> getCustomerOrders(Long customerId, int pageNum, int pageSize, String status);

    Page<CustomerOrder> getFarmOrders(Long farmId, int pageNum, int pageSize, String status);

    CustomerOrder confirmOrder(Long orderId);

    CustomerOrder shipOrder(Long orderId, String trackingNo, String logisticsCompany);

    CustomerOrder deliverOrder(Long orderId);

    CustomerOrder cancelOrder(Long orderId, Long operatorId);

    void reviewOrder(Long orderId, Long customerId, Integer rating, String content, String images);
}
