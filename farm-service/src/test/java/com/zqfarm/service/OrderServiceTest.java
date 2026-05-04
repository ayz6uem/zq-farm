package com.zqfarm.service;

import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.CustomerOrderMapper;
import com.zqfarm.entity.CustomerOrder;
import com.zqfarm.entity.dto.OrderDTO;
import com.zqfarm.entity.enums.OrderStatus;
import com.zqfarm.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("订单服务测试")
class OrderServiceTest {

    @Mock
    private CustomerOrderMapper orderMapper;

    @Mock
    private ProductService productService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    @DisplayName("测试订单状态流转 - PENDING -> CONFIRMED")
    void testOrderStatusTransition_PendingToConfirmed() {
        Long orderId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setStatus(OrderStatus.PENDING);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        CustomerOrder result = orderService.confirmOrder(orderId);

        assertEquals(OrderStatus.CONFIRMED, result.getStatus());
    }

    @Test
    @DisplayName("测试订单状态流转 - CONFIRMED -> PACKING")
    void testOrderStatusTransition_ConfirmedToPacking() {
        Long orderId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        CustomerOrder result = orderService.confirmOrder(orderId);

        assertEquals(OrderStatus.PACKING, result.getStatus());
    }

    @Test
    @DisplayName("测试订单状态流转 - PACKING -> SHIPPED")
    void testOrderStatusTransition_PackingToShipped() {
        Long orderId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setStatus(OrderStatus.PACKING);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        CustomerOrder result = orderService.shipOrder(orderId, "SF123456", "顺丰速运");

        assertEquals(OrderStatus.SHIPPED, result.getStatus());
        assertEquals("SF123456", result.getTrackingNo());
        assertEquals("顺丰速运", result.getLogisticsCompany());
    }

    @Test
    @DisplayName("测试订单状态流转 - SHIPPED -> DELIVERED")
    void testOrderStatusTransition_ShippedToDelivered() {
        Long orderId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setStatus(OrderStatus.SHIPPED);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        CustomerOrder result = orderService.deliverOrder(orderId);

        assertEquals(OrderStatus.DELIVERED, result.getStatus());
        assertNotNull(result.getDeliveredAt());
    }

    @Test
    @DisplayName("测试订单取消 - PENDING 状态可取消")
    void testCancelOrder_Pending() {
        Long orderId = 1L;
        Long customerId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.PENDING);
        order.setItems("[{\"productId\": 1, \"quantity\": 2}]");

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        CustomerOrder result = orderService.cancelOrder(orderId, customerId);

        assertEquals(OrderStatus.CANCELLED, result.getStatus());
    }

    @Test
    @DisplayName("测试订单取消 - CONFIRMED 状态可取消")
    void testCancelOrder_Confirmed() {
        Long orderId = 1L;
        Long customerId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setItems("[{\"productId\": 1, \"quantity\": 2}]");

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        CustomerOrder result = orderService.cancelOrder(orderId, customerId);

        assertEquals(OrderStatus.CANCELLED, result.getStatus());
    }

    @Test
    @DisplayName("测试订单取消 - SHIPPED 状态不可取消")
    void testCancelOrder_Shipped_NotAllowed() {
        Long orderId = 1L;
        Long customerId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.SHIPPED);

        when(orderMapper.selectById(orderId)).thenReturn(order);

        assertThrows(BusinessException.class, () -> orderService.cancelOrder(orderId, customerId));
    }

    @Test
    @DisplayName("测试订单取消 - DELIVERED 状态可申请退款")
    void testRefundOrder_Delivered() {
        Long orderId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setStatus(OrderStatus.DELIVERED);

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);

        assertTrue(order.getStatus().canTransitionTo(OrderStatus.REFUNDED));
    }

    @ParameterizedTest
    @MethodSource("invalidTransitions")
    @DisplayName("测试无效的状态转换")
    void testInvalidStatusTransitions(OrderStatus from, OrderStatus to) {
        assertFalse(from.canTransitionTo(to), 
            "从 " + from + " 到 " + to + " 应该是无效的状态转换");
    }

    static Stream<Arguments> invalidTransitions() {
        return Stream.of(
            Arguments.of(OrderStatus.PENDING, OrderStatus.SHIPPED),
            Arguments.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            Arguments.of(OrderStatus.DELIVERED, OrderStatus.PENDING),
            Arguments.of(OrderStatus.CANCELLED, OrderStatus.CONFIRMED),
            Arguments.of(OrderStatus.REFUNDED, OrderStatus.DELIVERED)
        );
    }

    @ParameterizedTest
    @MethodSource("validTransitions")
    @DisplayName("测试有效的状态转换")
    void testValidStatusTransitions(OrderStatus from, OrderStatus to) {
        assertTrue(from.canTransitionTo(to),
            "从 " + from + " 到 " + to + " 应该是有效的状态转换");
    }

    static Stream<Arguments> validTransitions() {
        return Stream.of(
            Arguments.of(OrderStatus.PENDING, OrderStatus.CONFIRMED),
            Arguments.of(OrderStatus.PENDING, OrderStatus.CANCELLED),
            Arguments.of(OrderStatus.CONFIRMED, OrderStatus.PACKING),
            Arguments.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            Arguments.of(OrderStatus.PACKING, OrderStatus.SHIPPED),
            Arguments.of(OrderStatus.PACKING, OrderStatus.CANCELLED),
            Arguments.of(OrderStatus.SHIPPED, OrderStatus.DELIVERED),
            Arguments.of(OrderStatus.DELIVERED, OrderStatus.REFUNDED)
        );
    }

    @Test
    @DisplayName("测试下单 - 库存扣减")
    void testCreateOrder_DecreaseStock() {
        OrderDTO.OrderItemDTO item = new OrderDTO.OrderItemDTO();
        item.setProductId(1L);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("10.00"));

        OrderDTO dto = new OrderDTO();
        dto.setCustomerName("测试用户");
        dto.setCustomerPhone("13800138000");
        dto.setShippingAddress("{\"province\":\"广东\",\"city\":\"深圳\"}");
        dto.setItems(List.of(item));

        when(orderMapper.insert(any(CustomerOrder.class))).thenReturn(1);
        doNothing().when(productService).decreaseStock(anyLong(), anyInt());

        CustomerOrder order = orderService.createOrder(dto, 1L);

        assertNotNull(order);
        assertNotNull(order.getOrderNo());
        assertTrue(order.getOrderNo().startsWith("ORD"));
        verify(productService).decreaseStock(1L, 2);
    }

    @Test
    @DisplayName("测试取消订单 - 库存恢复")
    void testCancelOrder_IncreaseStock() {
        Long orderId = 1L;
        Long customerId = 1L;
        CustomerOrder order = new CustomerOrder();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.PENDING);
        order.setItems("[{\"productId\": 1, \"quantity\": 2}]");

        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(orderMapper.updateById(any(CustomerOrder.class))).thenReturn(1);
        doNothing().when(productService).increaseStock(anyLong(), anyInt());

        CustomerOrder result = orderService.cancelOrder(orderId, customerId);

        assertEquals(OrderStatus.CANCELLED, result.getStatus());
        verify(productService).increaseStock(1L, 2);
    }
}
