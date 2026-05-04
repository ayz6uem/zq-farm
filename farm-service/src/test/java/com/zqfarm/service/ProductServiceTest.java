package com.zqfarm.service;

import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.ProductMapper;
import com.zqfarm.entity.Farm;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.dto.ProductDTO;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.entity.enums.ProductStatus;
import com.zqfarm.entity.enums.Unit;
import com.zqfarm.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("产品服务测试")
class ProductServiceTest {

    @Mock
    private ProductMapper productMapper;

    @Mock
    private FarmService farmService;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    @DisplayName("测试产品上架前置条件 - 有生产记录和质检报告")
    void testCanBeListed_WithValidRecords() {
        Long productId = 1L;
        when(productMapper.countProductionRecords(productId)).thenReturn(3);
        when(productMapper.countPassedQualityTests(productId)).thenReturn(1);

        boolean canList = productService.canBeListed(productId);

        assertTrue(canList);
        verify(productMapper).countProductionRecords(productId);
        verify(productMapper).countPassedQualityTests(productId);
    }

    @Test
    @DisplayName("测试产品上架前置条件 - 无生产记录")
    void testCanBeListed_NoProductionRecords() {
        Long productId = 1L;
        when(productMapper.countProductionRecords(productId)).thenReturn(0);
        when(productMapper.countPassedQualityTests(productId)).thenReturn(1);

        boolean canList = productService.canBeListed(productId);

        assertFalse(canList);
    }

    @Test
    @DisplayName("测试产品上架前置条件 - 无合格质检报告")
    void testCanBeListed_NoPassedQualityTests() {
        Long productId = 1L;
        when(productMapper.countProductionRecords(productId)).thenReturn(3);
        when(productMapper.countPassedQualityTests(productId)).thenReturn(0);

        boolean canList = productService.canBeListed(productId);

        assertFalse(canList);
    }

    @Test
    @DisplayName("测试产品上架 - 成功上架")
    void testListProduct_Success() {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        product.setStatus(ProductStatus.PRE_SALE);

        when(productMapper.selectById(productId)).thenReturn(product);
        when(productMapper.countProductionRecords(productId)).thenReturn(3);
        when(productMapper.countPassedQualityTests(productId)).thenReturn(1);
        when(productMapper.updateById(any(Product.class))).thenReturn(1);

        Product result = productService.listProduct(productId);

        assertEquals(ProductStatus.ON_SALE, result.getStatus());
    }

    @Test
    @DisplayName("测试产品上架 - 前置条件不满足")
    void testListProduct_Failed_Precondition() {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        product.setStatus(ProductStatus.PRE_SALE);

        when(productMapper.selectById(productId)).thenReturn(product);
        when(productMapper.countProductionRecords(productId)).thenReturn(0);
        when(productMapper.countPassedQualityTests(productId)).thenReturn(1);

        assertThrows(BusinessException.class, () -> productService.listProduct(productId));
    }

    @Test
    @DisplayName("测试创建产品 - 农场已审核")
    void testCreateProduct_ApprovedFarm() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.APPROVED);

        ProductDTO dto = new ProductDTO();
        dto.setName("测试产品");
        dto.setPrice(new BigDecimal("10.00"));
        dto.setStock(100);
        dto.setUnit(Unit.KG);

        when(farmService.getFarmById(farmId)).thenReturn(farm);
        when(productMapper.insert(any(Product.class))).thenReturn(1);

        Product product = productService.createProduct(dto, farmId, 1L);

        assertNotNull(product);
        assertEquals(ProductStatus.PRE_SALE, product.getStatus());
    }

    @Test
    @DisplayName("测试创建产品 - 农场未审核")
    void testCreateProduct_PendingFarm() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.PENDING);

        ProductDTO dto = new ProductDTO();
        dto.setName("测试产品");

        when(farmService.getFarmById(farmId)).thenReturn(farm);

        assertThrows(BusinessException.class, () -> productService.createProduct(dto, farmId, 1L));
    }

    @Test
    @DisplayName("测试库存扣减 - 并发安全 - 获取锁成功")
    void testDecreaseStock_Success() {
        Long productId = 1L;
        int quantity = 5;
        String lockKey = "stock:lock:" + productId;

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(eq(lockKey), any(), anyLong(), any())).thenReturn(true);
        when(productMapper.decreaseStock(productId, quantity)).thenReturn(1);

        productService.decreaseStock(productId, quantity);

        verify(valueOperations).setIfAbsent(eq(lockKey), any(), anyLong(), any());
        verify(productMapper).decreaseStock(productId, quantity);
        verify(redisTemplate).delete(lockKey);
    }

    @Test
    @DisplayName("测试库存扣减 - 并发安全 - 获取锁失败")
    void testDecreaseStock_LockFailed() {
        Long productId = 1L;
        int quantity = 5;
        String lockKey = "stock:lock:" + productId;

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(eq(lockKey), any(), anyLong(), any())).thenReturn(false);

        assertThrows(BusinessException.class, () -> productService.decreaseStock(productId, quantity));

        verify(productMapper, never()).decreaseStock(anyLong(), anyInt());
    }

    @Test
    @DisplayName("测试库存扣减 - 库存不足")
    void testDecreaseStock_InsufficientStock() {
        Long productId = 1L;
        int quantity = 100;
        String lockKey = "stock:lock:" + productId;

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(eq(lockKey), any(), anyLong(), any())).thenReturn(true);
        when(productMapper.decreaseStock(productId, quantity)).thenReturn(0);

        assertThrows(BusinessException.class, () -> productService.decreaseStock(productId, quantity));

        verify(redisTemplate).delete(lockKey);
    }

    @Test
    @DisplayName("测试库存恢复")
    void testIncreaseStock() {
        Long productId = 1L;
        int quantity = 5;

        when(productMapper.increaseStock(productId, quantity)).thenReturn(1);

        productService.increaseStock(productId, quantity);

        verify(productMapper).increaseStock(productId, quantity);
    }
}
